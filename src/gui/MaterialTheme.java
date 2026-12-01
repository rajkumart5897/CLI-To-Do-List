import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Window;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Material Design 2 color roles, typography, and a small elevation
 * (drop-shadow) helper, shared by every file under {@code src/gui}.
 *
 * <p>The theme has a light and a dark palette and three user-facing
 * modes: {@link Mode#LIGHT}, {@link Mode#DARK}, and {@link Mode#SYSTEM}
 * (follow the operating system's setting, re-checked while the app runs).
 * The color fields below are <em>not</em> constants: they hold the colors
 * of the active palette and are reassigned (on the Swing event thread)
 * when the theme changes. So custom components must read them at paint
 * time rather than caching them, and anything that sets a color
 * explicitly (a panel background, say) registers a listener with
 * {@link #addChangeListener} to re-apply it.
 *
 * <p>The palettes follow Material 2's role names
 * (primary/surface/background/error and their "on" colors) — see
 * https://m2.material.io/design/color/the-color-system.html and
 * https://m2.material.io/design/color/dark-theme.html — but with a softer
 * indigo accent and low-chroma neutrals instead of the stock saturated
 * purple/teal pair, which reads as harsh on a content-heavy screen. The
 * dark palette follows Material's dark-theme advice: dark grey (not pure
 * black) surfaces, a desaturated, lighter primary, and borders rather than
 * shadows to separate layers. This is hand-rolled on top of Swing, not a
 * copy of any library's code, so the project keeps its "Java standard
 * library only" build (see the top-level readme).
 */
public final class MaterialTheme {
    private MaterialTheme() {}

    /** What the user picked. {@code SYSTEM} resolves to light or dark at runtime. */
    public enum Mode { LIGHT, DARK, SYSTEM }

    private record Palette(
            boolean dark,
            Color background, Color surface, Color surfaceVariant,
            Color primary, Color primaryVariant, Color onPrimary, Color primaryContainer,
            Color error,
            Color onSurfaceHigh, Color onSurfaceMed, Color onSurfaceDisabled, Color divider,
            Color high, Color medium, Color low,
            Color overdueTint,
            Color splashTop, Color splashBottom, Color splashAccent,
            float shadow) {}

    private static final Palette LIGHT = new Palette(false,
            hex("#F2F4F9"), hex("#FFFFFF"), hex("#EBEEF5"),
            hex("#4C5FD5"), hex("#3A49B0"), hex("#FFFFFF"), hex("#E3E8FD"),
            hex("#C6394A"),
            hex("#1B1F2E"), hex("#596075"), hex("#9CA3B5"), hex("#E2E6EF"),
            hex("#C6394A"), hex("#B06A00"), hex("#1B8068"),
            hex("#FCEBED"),
            hex("#4C5FD5"), hex("#33409F"), hex("#DDE2FF"),
            1.0f);

    private static final Palette DARK = new Palette(true,
            hex("#101319"), hex("#1A1E27"), hex("#262B37"),
            hex("#8C9BFF"), hex("#AEB9FF"), hex("#0F1330"), hex("#28305A"),
            hex("#FF7A88"),
            hex("#E8EAF2"), hex("#A5ACBF"), hex("#6C7388"), hex("#2A2F3B"),
            hex("#FF7A88"), hex("#F0B055"), hex("#5BD1B0"),
            hex("#3A2329"),
            hex("#2E3A9E"), hex("#1B2160"), hex("#B7C0FF"),
            0.45f);

    // ---- active palette: reassigned on the EDT by applyPalette() ----
    public static boolean DARK_ACTIVE;
    public static Color BACKGROUND;
    public static Color SURFACE;
    public static Color SURFACE_VARIANT;
    public static Color PRIMARY;
    public static Color PRIMARY_VARIANT;
    public static Color ON_PRIMARY;
    public static Color SELECTION_TINT;
    public static Color ERROR;
    public static Color ON_SURFACE_HIGH;   // primary text
    public static Color ON_SURFACE_MED;    // secondary text
    public static Color ON_SURFACE_DISABLED;
    public static Color DIVIDER;
    public static Color HIGH;              // priority colors
    public static Color MEDIUM;
    public static Color LOW;
    public static Color OVERDUE_TINT;
    public static Color SPLASH_TOP;
    public static Color SPLASH_BOTTOM;
    public static Color SPLASH_ACCENT;
    private static float shadowScale = 1.0f;

    // Scaled once through UiScale so text is the right physical size on a
    // fractional Linux/BSD scale that the JDK itself isn't already
    // handling (see UiScale/UiScaleConfig); a no-op (the plain size below)
    // everywhere else.
    public static final Font FONT_TITLE = UiScale.font(new Font(Font.SANS_SERIF, Font.BOLD, 20));
    public static final Font FONT_BODY = UiScale.font(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
    public static final Font FONT_BUTTON = UiScale.font(new Font(Font.SANS_SERIF, Font.BOLD, 12));
    public static final Font FONT_CAPTION = UiScale.font(new Font(Font.SANS_SERIF, Font.PLAIN, 12));

    private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();
    private static volatile Mode mode = Mode.SYSTEM;
    private static boolean watcherStarted;

    static {
        applyPalette(LIGHT); // so the fields are never null, even before apply()
    }

    private static Color hex(String s) {
        return Color.decode(s);
    }

    // ---- public API ----

    /**
     * Applies the theme process-wide for the first time: anti-aliased
     * text, the chosen palette, and Nimbus (the JDK's own built-in look
     * and feel) with its color keys overridden, so the few standard Swing
     * controls still in use (option-pane dialogs, tooltips) pick up the
     * palette too. Falls back to the platform default quietly if Nimbus
     * isn't available.
     */
    public static void apply(Mode initial) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        mode = initial == null ? Mode.SYSTEM : initial;
        applyPalette(resolveDark() ? DARK : LIGHT);
        installLookAndFeel();
        startSystemWatcher();
    }

    public static Mode getMode() {
        return mode;
    }

    /**
     * Switches theme mode live: swaps the palette, rebuilds the look and
     * feel, refreshes every open window, then notifies listeners so they
     * can re-apply any explicitly-set colors. Call on the event thread.
     */
    public static void setMode(Mode newMode) {
        if (newMode == null || newMode == mode) {
            return;
        }
        mode = newMode;
        reapply();
    }

    /** Registers a callback run (on the EDT) after every theme change. */
    public static void addChangeListener(Runnable r) {
        LISTENERS.add(r);
    }

    public static void removeChangeListener(Runnable r) {
        LISTENERS.remove(r);
    }

    // ---- internals ----

    private static boolean resolveDark() {
        return switch (mode) {
            case LIGHT -> false;
            case DARK -> true;
            case SYSTEM -> SystemTheme.isDark();
        };
    }

    private static void reapply() {
        applyPalette(resolveDark() ? DARK : LIGHT);
        installLookAndFeel();
        for (Window w : Window.getWindows()) {
            SwingUtilities.updateComponentTreeUI(w);
        }
        for (Runnable r : LISTENERS) {
            r.run();
        }
        for (Window w : Window.getWindows()) {
            w.repaint();
        }
    }

    private static void applyPalette(Palette p) {
        DARK_ACTIVE = p.dark();
        BACKGROUND = p.background();
        SURFACE = p.surface();
        SURFACE_VARIANT = p.surfaceVariant();
        PRIMARY = p.primary();
        PRIMARY_VARIANT = p.primaryVariant();
        ON_PRIMARY = p.onPrimary();
        SELECTION_TINT = p.primaryContainer();
        ERROR = p.error();
        ON_SURFACE_HIGH = p.onSurfaceHigh();
        ON_SURFACE_MED = p.onSurfaceMed();
        ON_SURFACE_DISABLED = p.onSurfaceDisabled();
        DIVIDER = p.divider();
        HIGH = p.high();
        MEDIUM = p.medium();
        LOW = p.low();
        OVERDUE_TINT = p.overdueTint();
        SPLASH_TOP = p.splashTop();
        SPLASH_BOTTOM = p.splashBottom();
        SPLASH_ACCENT = p.splashAccent();
        shadowScale = p.shadow();
    }

    /**
     * (Re)installs Nimbus with its base color keys pointed at the active
     * palette. A fresh look-and-feel instance is created each time because
     * Nimbus derives its colors once, when it is initialized.
     */
    private static void installLookAndFeel() {
        try {
            boolean d = DARK_ACTIVE;
            UIManager.put("control", BACKGROUND);
            UIManager.put("info", SURFACE);
            UIManager.put("nimbusBase", d ? hex("#3A4156") : hex("#B8C0DD"));
            UIManager.put("nimbusBlueGrey", d ? hex("#2B3040") : hex("#DDE1EE"));
            UIManager.put("nimbusLightBackground", SURFACE);
            UIManager.put("text", ON_SURFACE_HIGH);
            UIManager.put("nimbusDisabledText", ON_SURFACE_DISABLED);
            UIManager.put("nimbusSelectionBackground", PRIMARY);
            UIManager.put("nimbusSelectedText", ON_PRIMARY);
            UIManager.put("nimbusFocus", PRIMARY);
            UIManager.put("nimbusOrange", PRIMARY);
            UIManager.put("Table.showGrid", false);
            UIManager.put("defaultFont", FONT_BODY);
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Keep going with whatever default L&F the platform provides.
        }
    }

    /**
     * While the mode is SYSTEM, re-checks the OS setting every few seconds
     * on a daemon thread (the check shells out, so it must stay off the
     * event thread) and re-applies the theme if it changed.
     */
    private static synchronized void startSystemWatcher() {
        if (watcherStarted) {
            return;
        }
        watcherStarted = true;
        Thread t = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(4000);
                } catch (InterruptedException e) {
                    return;
                }
                if (mode != Mode.SYSTEM) {
                    continue;
                }
                boolean dark = SystemTheme.isDark();
                SwingUtilities.invokeLater(() -> {
                    if (mode == Mode.SYSTEM && dark != DARK_ACTIVE) {
                        reapply();
                    }
                });
            }
        }, "theme-watcher");
        t.setDaemon(true);
        t.start();
    }

    /** Mixes {@code over} into {@code base} by {@code amount} (0..1), fully opaque. */
    public static Color mix(Color base, Color over, float amount) {
        int r = Math.round(base.getRed() + (over.getRed() - base.getRed()) * amount);
        int g = Math.round(base.getGreen() + (over.getGreen() - base.getGreen()) * amount);
        int b = Math.round(base.getBlue() + (over.getBlue() - base.getBlue()) * amount);
        return new Color(r, g, b);
    }

    /**
     * Paints a soft drop shadow under a rounded rectangle, approximating
     * the given elevation (in dp) with a few stacked, decreasingly-opaque
     * offset layers. In the dark theme shadows are barely visible against
     * dark surfaces, so they are toned down and callers rely on a 1px
     * outline instead. Callers fill the actual surface shape on top.
     */
    public static void paintElevation(Graphics2D g2, int x, int y, int w, int h, int arc, int dp) {
        int layers = Math.max(3, Math.min(dp + 2, 10));
        for (int i = layers; i >= 1; i--) {
            int offset = Math.max(1, Math.round(dp * (i / (float) layers)));
            int alpha = Math.round(Math.max(1, 14 - i * 2) * shadowScale);
            g2.setColor(new Color(10, 15, 40, alpha));
            g2.fillRoundRect(x, y + offset, w, h, arc, arc);
        }
    }

    /** Strength of shadows in the active theme, 0..1 (used by custom-painted bars). */
    public static float shadowScale() {
        return shadowScale;
    }
}

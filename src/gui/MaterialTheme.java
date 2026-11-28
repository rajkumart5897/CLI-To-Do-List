import javax.swing.UIManager;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;

/**
 * Material Design 2 color roles, typography, and a small elevation
 * (drop-shadow) helper, shared by every file under {@code src/gui}.
 *
 * Values follow Material 2's default light theme color roles and
 * elevation levels (primary/secondary/surface/background/error, and the
 * 1dp/4dp/6dp card/app-bar/FAB elevations) — see
 * https://m2.material.io/design/color/the-color-system.html and
 * https://m2.material.io/design/environment/elevation.html. This is a
 * hand-rolled reading of those values on top of Swing, not a copy of any
 * library's code, so the project keeps its "Java standard library only"
 * build (see the top-level readme).
 */
public final class MaterialTheme {
    private MaterialTheme() {}

    // ---- color roles (Material 2 default light theme) ----
    public static final Color PRIMARY = Color.decode("#6200EE");
    public static final Color PRIMARY_VARIANT = Color.decode("#3700B3");
    public static final Color SECONDARY = Color.decode("#03DAC6");
    public static final Color SECONDARY_VARIANT = Color.decode("#018786");
    public static final Color BACKGROUND = Color.decode("#F5F5F5");
    public static final Color SURFACE = Color.WHITE;
    public static final Color ERROR = Color.decode("#B00020");

    public static final Color ON_PRIMARY = Color.WHITE;
    public static final Color ON_SECONDARY = Color.BLACK;
    public static final Color ON_SURFACE_HIGH = new Color(0, 0, 0, 222);  // ~87% black: primary text
    public static final Color ON_SURFACE_MED = new Color(0, 0, 0, 153);   // ~60% black: secondary text
    public static final Color ON_SURFACE_DISABLED = new Color(0, 0, 0, 97); // ~38% black
    public static final Color DIVIDER = new Color(0, 0, 0, 31);          // ~12% black

    // Semantic aliases used around the GUI (priority colors, overdue tint).
    public static final Color HIGH = Color.decode("#B00020");
    public static final Color MEDIUM = Color.decode("#F57C00");
    public static final Color LOW = SECONDARY_VARIANT;
    public static final Color OVERDUE_TINT = Color.decode("#FDEBEC");
    public static final Color ROW_STRIPE = Color.decode("#FAFAFA");
    public static final Color SELECTION_TINT = Color.decode("#EDE7F6");

    public static final Font FONT_TITLE = new Font(Font.SANS_SERIF, Font.BOLD, 18);
    public static final Font FONT_BODY = new Font(Font.SANS_SERIF, Font.PLAIN, 13);
    public static final Font FONT_BUTTON = new Font(Font.SANS_SERIF, Font.BOLD, 12);
    public static final Font FONT_CAPTION = new Font(Font.SANS_SERIF, Font.PLAIN, 12);

    /**
     * Applies the theme process-wide: anti-aliased text, and Nimbus (the
     * JDK's own built-in, modern-ish look and feel) with its color keys
     * overridden to the Material roles above, so standard Swing controls
     * (combo boxes, scroll bars, text fields) pick up the palette too.
     * Falls back to the platform default quietly if Nimbus isn't available.
     */
    public static void apply() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.put("nimbusBase", PRIMARY);
            UIManager.put("nimbusBlueGrey", Color.decode("#E0E0E0"));
            UIManager.put("control", BACKGROUND);
            UIManager.put("info", SURFACE);
            UIManager.put("nimbusLightBackground", SURFACE);
            UIManager.put("text", ON_SURFACE_HIGH);
            UIManager.put("nimbusSelectionBackground", SELECTION_TINT);
            UIManager.put("nimbusSelectedText", ON_SURFACE_HIGH);
            UIManager.put("nimbusFocus", PRIMARY);
            UIManager.put("nimbusOrange", SECONDARY);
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
     * Paints a soft Material-style drop shadow under a rounded rectangle,
     * approximating the given elevation (in dp) with a few stacked,
     * decreasingly-opaque offset layers. Callers fill the actual surface
     * shape in {@code SURFACE} (or another role) on top of this.
     */
    public static void paintElevation(Graphics2D g2, int x, int y, int w, int h, int arc, int dp) {
        int layers = Math.max(3, Math.min(dp + 2, 10));
        for (int i = layers; i >= 1; i--) {
            int offset = Math.max(1, Math.round(dp * (i / (float) layers)));
            int alpha = Math.max(2, 20 - (i * 2));
            g2.setColor(new Color(0, 0, 0, alpha));
            g2.fillRoundRect(x, y + offset, w, h, arc, arc);
        }
    }
}

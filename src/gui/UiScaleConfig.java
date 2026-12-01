import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Chooses the one app-level scale factor {@link UiScale} applies, per the
 * rule stated there: a no-op (1.0) on Windows/macOS and for whole-number
 * scales on Linux/BSD, since the JDK already scales those cases itself;
 * only a genuinely <em>fractional</em> Linux/BSD desktop scale (125%,
 * 150%, ...) that the JDK hasn't already applied gets scaled here.
 *
 * <p>Decided in this order:
 * <ol>
 *   <li>A scale the person set themselves in the Settings screen (or by
 *       hand in {@code gui.properties}), via {@link GuiSettings#loadScale()},
 *       always wins, on every platform.</li>
 *   <li>Otherwise, on Windows/macOS -- or when an explicit JDK-level
 *       override ({@code -Dsun.java2d.uiScale=...}) is already in play, or
 *       when the JDK's own {@link GraphicsConfiguration} already reports a
 *       fractional transform (seen on some newer JDK/Wayland setups) --
 *       this returns 1.0: scaling again here would double-apply it.</li>
 *   <li>Otherwise, on Linux/BSD, the desktop's own scale hint is read
 *       best-effort from well-known sources ({@code GDK_DPI_SCALE},
 *       {@code QT_SCALE_FACTOR}, or the X11 {@code Xft.dpi} resource) and
 *       used only if it's genuinely fractional; a whole-number hint is
 *       left to the JDK's own integer HiDPI handling, same as case 2.</li>
 * </ol>
 *
 * <p>Every detection step is best-effort and swallows its own failures
 * (missing tool, no display, unreadable property) the same way the rest
 * of the GUI's preference handling does: a scale that can't be determined
 * just means 100%, never a crash. The result doesn't change while the
 * app runs, so it's computed once and cached.
 */
final class UiScaleConfig {
    /** Smallest/largest scale this app will apply itself or accept as a manual override. */
    static final double MIN = 0.5;
    static final double MAX = 3.0;

    private static final Pattern XFT_DPI = Pattern.compile("Xft\\.dpi:\\s*(\\d+(?:\\.\\d+)?)");

    private static volatile Double cached;

    private UiScaleConfig() {}

    static double appScale() {
        Double c = cached;
        if (c == null) {
            synchronized (UiScaleConfig.class) {
                c = cached;
                if (c == null) {
                    c = clamp(compute());
                    cached = c;
                }
            }
        }
        return c;
    }

    private static double compute() {
        double manual = GuiSettings.loadScale();
        return manual > 0 ? manual : autoDetect();
    }

    private static double autoDetect() {
        if (!looksLikeLinuxOrBsd()) {
            return 1.0; // Windows/macOS: the JDK already scales the whole UI itself
        }
        if (System.getProperty("sun.java2d.uiScale") != null) {
            return 1.0; // an explicit JDK-level override is already in play; don't double it
        }
        double jdkScale = jdkReportedScale();
        if (jdkScale > 0 && isFractional(jdkScale)) {
            // The JDK's own graphics pipeline already reports a fractional
            // transform (happens on some JDK/Wayland combinations) -- it is
            // already applying the scale, so this app must not apply it again.
            return 1.0;
        }
        double desktopScale = desktopScaleHint();
        if (desktopScale <= 0 || !isFractional(desktopScale)) {
            // No usable hint, or a whole-number one: either there's nothing
            // to do, or the JDK's own integer HiDPI handling already covers it.
            return 1.0;
        }
        return desktopScale;
    }

    private static boolean looksLikeLinuxOrBsd() {
        String os = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        return os.contains("nux") || os.contains("nix") || os.contains("bsd") || os.contains("aix") || os.contains("sunos");
    }

    /** The scale the JDK's own graphics pipeline is already applying to the default screen, or -1 if that can't be determined. */
    private static double jdkReportedScale() {
        try {
            if (GraphicsEnvironment.isHeadless()) {
                return -1;
            }
            GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration();
            double s = gc.getDefaultTransform().getScaleX();
            return s > 0 ? s : -1;
        } catch (Throwable t) {
            // DISPLAY set but unreachable throws AWTError the first time, then
            // NoClassDefFoundError on every call after (a failed class init is
            // sticky for the life of the JVM) -- neither is a RuntimeException.
            // Either way this method's whole job is best-effort: if the JDK's
            // own scale can't be read, fall back rather than crash the app over
            // it. (If the display is genuinely unreachable the rest of the GUI
            // is about to fail anyway, with its own, clearer error.)
            return -1;
        }
    }

    /** Best-effort desktop scale hint from common desktop-environment conventions, or -1 if none is found. */
    private static double desktopScaleHint() {
        double v = parseEnvDouble("GDK_DPI_SCALE"); // GTK/GNOME's fractional-scaling workaround
        if (v > 0) return v;
        v = parseEnvDouble("QT_SCALE_FACTOR"); // Qt/KDE's equivalent
        if (v > 0) return v;
        return xftDpiScale(); // plain X11: the Xft.dpi resource most desktops still set
    }

    private static double parseEnvDouble(String name) {
        String raw = System.getenv(name);
        if (raw == null || raw.isBlank()) {
            return -1;
        }
        try {
            double v = Double.parseDouble(raw.trim());
            return v > 0 ? v : -1;
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    /** Reads the X11 "Xft.dpi" resource via {@code xrdb -query} and converts it to a scale factor relative to 96 dpi. */
    private static double xftDpiScale() {
        try {
            Process p = new ProcessBuilder("xrdb", "-query").redirectErrorStream(true).start();
            StringBuilder out = new StringBuilder();
            try (InputStreamReader reader = new InputStreamReader(p.getInputStream(), StandardCharsets.UTF_8)) {
                char[] buf = new char[2048];
                int n;
                while ((n = reader.read(buf)) != -1) {
                    out.append(buf, 0, n);
                }
            }
            if (!p.waitFor(1500, TimeUnit.MILLISECONDS)) {
                p.destroyForcibly();
                return -1;
            }
            Matcher m = XFT_DPI.matcher(out);
            if (m.find()) {
                double dpi = Double.parseDouble(m.group(1));
                return dpi > 0 ? dpi / 96.0 : -1;
            }
        } catch (IOException ignored) {
            // no xrdb / no X11 to ask -- treated as "no hint", not a failure
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        return -1;
    }

    private static boolean isFractional(double scale) {
        return Math.abs(scale - Math.rint(scale)) > 0.02;
    }

    private static double clamp(double v) {
        if (Double.isNaN(v) || v <= 0) {
            return 1.0;
        }
        return Math.max(MIN, Math.min(MAX, v));
    }
}

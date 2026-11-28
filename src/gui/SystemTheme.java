import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

/**
 * Detects whether the operating system is currently set to a dark
 * appearance. Java's standard library has no API for this, so it asks the
 * platform's own tools — {@code defaults} on macOS, {@code reg} on
 * Windows, and {@code gsettings} / KDE's config file / {@code GTK_THEME}
 * on Linux and BSD — with a short timeout, and treats any failure as
 * "light". Calls shell out, so keep them off the event thread (the theme
 * watcher does).
 */
final class SystemTheme {
    private SystemTheme() {}

    static boolean isDark() {
        String os = System.getProperty("os.name", "").toLowerCase();
        try {
            if (os.contains("mac")) {
                return run("defaults", "read", "-g", "AppleInterfaceStyle").trim().equalsIgnoreCase("Dark");
            }
            if (os.contains("win")) {
                String out = run("reg", "query",
                        "HKCU\\Software\\Microsoft\\Windows\\CurrentVersion\\Themes\\Personalize",
                        "/v", "AppsUseLightTheme");
                return out.contains("0x0");
            }
            return linuxIsDark();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean linuxIsDark() {
        String gtkEnv = System.getenv("GTK_THEME");
        if (gtkEnv != null && gtkEnv.toLowerCase().contains("dark")) {
            return true;
        }
        // GNOME 42+ (and most GTK desktops): the explicit color-scheme preference.
        String scheme = run("gsettings", "get", "org.gnome.desktop.interface", "color-scheme").toLowerCase();
        if (scheme.contains("prefer-dark")) {
            return true;
        }
        if (scheme.contains("prefer-light")) {
            return false;
        }
        // Older GNOME / other GTK desktops: infer from the theme's name.
        String gtkTheme = run("gsettings", "get", "org.gnome.desktop.interface", "gtk-theme").toLowerCase();
        if (gtkTheme.contains("dark")) {
            return true;
        }
        // KDE Plasma: the active color scheme's name.
        Path kde = Path.of(System.getProperty("user.home", "."), ".config", "kdeglobals");
        try {
            if (Files.isReadable(kde)) {
                for (String line : Files.readAllLines(kde, StandardCharsets.UTF_8)) {
                    if (line.startsWith("ColorScheme=")) {
                        return line.toLowerCase().contains("dark");
                    }
                }
            }
        } catch (IOException ignored) {
            // fall through to light
        }
        return false;
    }

    /** Runs a command and returns its stdout, or "" if it fails, is missing, or hangs. */
    private static String run(String... cmd) {
        try {
            Process p = new ProcessBuilder(cmd).redirectErrorStream(false).start();
            p.getOutputStream().close();
            byte[] out = p.getInputStream().readAllBytes();
            if (!p.waitFor(1500, TimeUnit.MILLISECONDS)) {
                p.destroyForcibly();
                return "";
            }
            return p.exitValue() == 0 ? new String(out, StandardCharsets.UTF_8) : "";
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return "";
        }
    }
}

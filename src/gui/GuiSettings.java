import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Properties;

/**
 * The GUI's small preferences file, {@code ~/.todo-cli/gui.properties},
 * stored next to {@code tasks.csv}: the theme mode ({@code theme}) and the
 * display scale ({@code scale}, {@code auto} or a number such as
 * {@code 1.25}). Every failure is swallowed: a preference that can't be
 * read or saved should never get in the way of using the app.
 *
 * <p>This class is read before the AWT toolkit starts (see
 * {@link UiScaleConfig}), so it must not touch AWT itself.
 */
final class GuiSettings {
    private static final String KEY_THEME = "theme";
    private static final String KEY_SCALE = "scale";

    private GuiSettings() {}

    private static Path file() {
        return TaskStorage.defaultLocation().resolveSibling("gui.properties");
    }

    private static Properties read() {
        Properties p = new Properties();
        Path f = file();
        if (Files.isReadable(f)) {
            try (InputStream in = Files.newInputStream(f)) {
                p.load(in);
            } catch (IOException ignored) {
                // treated as "nothing saved"
            }
        }
        return p;
    }

    private static void write(Properties p) {
        Path f = file();
        try {
            Files.createDirectories(f.getParent());
            try (OutputStream out = Files.newOutputStream(f)) {
                p.store(out, "To-Do List GUI settings");
            }
        } catch (IOException ignored) {
            // Preference simply won't persist this time.
        }
    }

    /** The saved theme mode, or {@link MaterialTheme.Mode#SYSTEM} if none/invalid. */
    static MaterialTheme.Mode loadThemeMode() {
        try {
            return MaterialTheme.Mode.valueOf(read().getProperty(KEY_THEME, "system").trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            return MaterialTheme.Mode.SYSTEM;
        }
    }

    static void saveThemeMode(MaterialTheme.Mode mode) {
        Properties p = read();
        p.setProperty(KEY_THEME, mode.name().toLowerCase(Locale.ROOT));
        write(p);
    }

    /**
     * The saved display scale: 0 for automatic (also what a missing or
     * invalid value means), otherwise a factor such as 1.25 for 125%.
     */
    static double loadScale() {
        String raw = read().getProperty(KEY_SCALE, "auto").trim();
        try {
            double v = Double.parseDouble(raw.endsWith("%") ? raw.substring(0, raw.length() - 1) : raw);
            if (raw.endsWith("%")) {
                v /= 100.0;
            }
            return v >= UiScaleConfig.MIN && v <= UiScaleConfig.MAX ? v : 0;
        } catch (NumberFormatException e) {
            return 0; // "auto", or junk
        }
    }

    /** Saves the display scale; 0 (or less) means automatic. Applies on the next launch. */
    static void saveScale(double scale) {
        Properties p = read();
        p.setProperty(KEY_SCALE, scale > 0 ? String.format(Locale.ROOT, "%.2f", scale).replaceAll("0+$", "")
                .replaceAll("\\.$", ".0") : "auto");
        write(p);
    }
}

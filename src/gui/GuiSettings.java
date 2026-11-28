import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * The GUI's small preferences file, {@code ~/.todo-cli/gui.properties},
 * stored next to {@code tasks.csv}. Currently just the theme mode. Every
 * failure is swallowed: a preference that can't be read or saved should
 * never get in the way of using the app.
 */
final class GuiSettings {
    private static final String KEY_THEME = "theme";

    private GuiSettings() {}

    private static Path file() {
        return TaskStorage.defaultLocation().resolveSibling("gui.properties");
    }

    /** The saved theme mode, or {@link MaterialTheme.Mode#SYSTEM} if none/invalid. */
    static MaterialTheme.Mode loadThemeMode() {
        Path f = file();
        if (!Files.isReadable(f)) {
            return MaterialTheme.Mode.SYSTEM;
        }
        try (InputStream in = Files.newInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            return MaterialTheme.Mode.valueOf(p.getProperty(KEY_THEME, "system").trim().toUpperCase());
        } catch (IOException | IllegalArgumentException e) {
            return MaterialTheme.Mode.SYSTEM;
        }
    }

    static void saveThemeMode(MaterialTheme.Mode mode) {
        Path f = file();
        try {
            Files.createDirectories(f.getParent());
            Properties p = new Properties();
            if (Files.isReadable(f)) {
                try (InputStream in = Files.newInputStream(f)) {
                    p.load(in);
                }
            }
            p.setProperty(KEY_THEME, mode.name().toLowerCase());
            try (OutputStream out = Files.newOutputStream(f)) {
                p.store(out, "To-Do List GUI settings");
            }
        } catch (IOException ignored) {
            // Preference simply won't persist this time.
        }
    }
}

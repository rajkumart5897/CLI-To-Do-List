import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Properties;
import java.util.TreeMap;
import java.util.regex.Pattern;

/**
 * Generic key/value configuration, backing {@code todo config get/set/
 * unset/list}. Stored at {@code ~/.todo-cli/config.properties} (or
 * {@code $TODO_CLI_HOME/config.properties}) -- see {@link #baseDir()},
 * which is also where {@link AuthSession} and per-identity task files
 * live, so the whole app agrees on one base directory.
 *
 * Deliberately free-form (any key users want is accepted) rather than a
 * fixed allow-list, the same spirit as {@code git config}: today the app
 * only reads back a handful of known keys itself (auth.google.clientId,
 * auth.google.clientSecret, auth.github.clientId -- see
 * {@link OAuthProvider}), but nothing stops a key from being used purely
 * for the user's own scripting/reference.
 */
public final class Settings {
    private static final String FILE_NAME = "config.properties";

    /** Keys may contain letters, digits, '.', '-', '_' -- deliberately not arbitrary text. */
    private static final Pattern VALID_KEY = Pattern.compile("[A-Za-z0-9._-]+");

    private final Path file;
    private final Properties props = new Properties();

    private Settings(Path file) {
        this.file = file;
    }

    /**
     * The base directory every piece of this app's local state lives
     * under: tasks (anonymous and per-identity), config, and the current
     * login session. A {@code TODO_CLI_HOME} environment variable
     * overrides it, same as {@link TaskStorage#defaultLocation()} already
     * documented (kept here as the one place that logic lives now, with
     * TaskStorage's own copy delegating to it for backward compatibility).
     */
    public static Path baseDir() {
        String override = System.getenv("TODO_CLI_HOME");
        if (override != null && !override.isBlank()) {
            return Path.of(override);
        }
        String home = System.getProperty("user.home", ".");
        return Path.of(home, ".todo-cli");
    }

    private static Path file() {
        return baseDir().resolve(FILE_NAME);
    }

    /** Loads the settings file, or an empty settings object if none exists yet (never fails the app). */
    public static Settings load() {
        Settings s = new Settings(file());
        if (Files.isReadable(s.file)) {
            try (InputStream in = Files.newInputStream(s.file)) {
                s.props.load(in);
            } catch (IOException ignored) {
                // A corrupt/unreadable config file just means "no settings yet", not a crash.
            }
        }
        return s;
    }

    public static void validateKey(String key) {
        if (key == null || key.isBlank() || !VALID_KEY.matcher(key).matches()) {
            throw new IllegalArgumentException(
                    "Invalid config key '" + key + "' (letters, digits, '.', '-', '_' only).");
        }
    }

    public java.util.Optional<String> get(String key) {
        validateKey(key);
        return java.util.Optional.ofNullable(props.getProperty(key));
    }

    public void set(String key, String value) throws IOException {
        validateKey(key);
        if (value == null) {
            throw new IllegalArgumentException("Value for '" + key + "' cannot be null.");
        }
        props.setProperty(key, value);
        save();
    }

    /** @return true if the key existed and was removed; false if it wasn't set. */
    public boolean unset(String key) throws IOException {
        validateKey(key);
        if (props.remove(key) == null) {
            return false;
        }
        save();
        return true;
    }

    /** All settings, key-sorted, for `todo config list`. */
    public Map<String, String> all() {
        Map<String, String> sorted = new TreeMap<>();
        for (String name : props.stringPropertyNames()) {
            sorted.put(name, props.getProperty(name));
        }
        return sorted;
    }

    private void save() throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream out = Files.newOutputStream(file)) {
            props.store(out, "todo-cli settings -- see 'todo config --help'");
        }
        FilePermissions.restrictToOwner(file);
    }
}

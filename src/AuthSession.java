import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.Optional;
import java.util.Properties;

/**
 * {@code todo auth login/logout/status}: device-flow sign-in against
 * Google or GitHub, used purely to tell local users' task files apart --
 * see {@link LegalText#PRIVACY} for exactly what that does and doesn't
 * mean. There is no cloud sync here; logging in never uploads a task.
 * What it changes is which *local* CSV file {@link TaskStorage} reads
 * from and writes to, via {@link #currentTaskFile()}.
 *
 * The signed-in identity (provider, provider-assigned id, email,
 * display name, and when the login happened) is kept in a small
 * properties file at {@code <baseDir>/session.properties}, permission-
 * restricted to the owner the same way {@link Settings} restricts its
 * own file -- this is the one file in the app that would actually be
 * sensitive if read by someone else on a shared machine.
 */
public final class AuthSession {
    private static final String FILE_NAME = "session.properties";

    private AuthSession() {}

    private static Path file() {
        return Settings.baseDir().resolve(FILE_NAME);
    }

    /** The signed-in identity, or empty if nobody is logged in (the normal, default state). */
    public static Optional<OAuthProvider.Identity> current() {
        Path f = file();
        if (!Files.isReadable(f)) {
            return Optional.empty();
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            return Optional.empty(); // a corrupt session file just means "logged out", not a crash
        }
        String provider = p.getProperty("provider");
        String id = p.getProperty("id");
        if (provider == null || id == null) {
            return Optional.empty();
        }
        return Optional.of(new OAuthProvider.Identity(provider, id, p.getProperty("email"), p.getProperty("displayName")));
    }

    /**
     * Runs the full device-flow login against {@code provider} end to end:
     * requests a device/user code, prints it for the person to enter in
     * their browser, polls until they approve it, fetches who they are,
     * and persists that as the active session. Any failure (missing
     * client id, network error, denial, expiry) surfaces as an unchecked
     * {@link OAuthProvider.AuthException} with a message meant to be
     * printed as-is.
     */
    public static void login(OAuthProvider provider, Settings settings, PrintStream out) throws IOException, InterruptedException {
        String clientId = settings.get(provider.clientIdConfigKey()).orElse(null);
        if (clientId == null || clientId.isBlank()) {
            throw new OAuthProvider.AuthException(
                    "No " + provider.displayName() + " OAuth client id configured. Set one with:\n"
                    + "  todo config set " + provider.clientIdConfigKey() + " <your-client-id>\n"
                    + "See docs/oauth-setup.md for how to create one (it's free and takes a couple of minutes).");
        }
        String clientSecret = null;
        if (provider.needsClientSecret()) {
            clientSecret = settings.get(provider.clientSecretConfigKey()).orElse(null);
            if (clientSecret == null || clientSecret.isBlank()) {
                throw new OAuthProvider.AuthException(
                        "No " + provider.displayName() + " OAuth client secret configured. Set one with:\n"
                        + "  todo config set " + provider.clientSecretConfigKey() + " <your-client-secret>\n"
                        + "See docs/oauth-setup.md for where to find it.");
            }
        }

        OAuthProvider.DeviceCode code = provider.requestDeviceCode(clientId);
        out.println("To sign in with " + provider.displayName() + ", open:");
        out.println("  " + code.verificationUri());
        out.println("and enter this code when asked:");
        out.println();
        out.println("  " + code.userCode());
        out.println();
        out.println("Waiting for approval...");

        String accessToken = provider.pollForToken(clientId, clientSecret, code);
        OAuthProvider.Identity identity = provider.fetchIdentity(accessToken);
        save(identity);

        out.println("Signed in as " + describe(identity) + ".");
        out.println("Your tasks are now stored separately under this identity -- see 'todo auth status'.");
    }

    /** @return true if someone was logged in and is now logged out; false if nobody was logged in. */
    public static boolean logout() throws IOException {
        Path f = file();
        if (!Files.isReadable(f)) {
            return false;
        }
        Files.delete(f);
        return true;
    }

    public static String statusText() {
        Optional<OAuthProvider.Identity> identity = current();
        if (identity.isEmpty()) {
            return "Not logged in. Tasks are stored at the default location (" + TaskStorage.defaultLocation() + ").\n"
                    + "Run 'todo auth login google' or 'todo auth login github' to sign in.";
        }
        Path f = file();
        String since = "";
        try {
            Properties p = new Properties();
            try (InputStream in = Files.newInputStream(f)) {
                p.load(in);
            }
            String raw = p.getProperty("loggedInAt");
            if (raw != null) {
                since = " (since " + Instant.parse(raw).toString().replace("T", " ").replace("Z", " UTC") + ")";
            }
        } catch (Exception ignored) {
            // Cosmetic only -- still report the identity itself below.
        }
        return "Logged in as " + describe(identity.get()) + since + ".\n"
                + "Tasks for this identity are stored at " + taskFileFor(identity.get()) + ".";
    }

    /** The CSV file the currently active identity's tasks live in, or the anonymous default if nobody is logged in. */
    public static Path currentTaskFile() {
        return current().map(AuthSession::taskFileFor).orElseGet(TaskStorage::defaultLocation);
    }

    /**
     * Where one identity's tasks live: {@code <baseDir>/identities/<provider>/<key>/tasks.csv}.
     * {@code <key>} is a short hash of the provider's own user id rather
     * than the id or email verbatim, so a directory listing on a shared
     * machine doesn't itself expose anyone's email address or numeric
     * account id -- see {@link LegalText#PRIVACY}.
     */
    static Path taskFileFor(OAuthProvider.Identity identity) {
        return Settings.baseDir()
                .resolve("identities")
                .resolve(identity.provider())
                .resolve(shortHash(identity.id()))
                .resolve("tasks.csv");
    }

    /**
     * Persists {@code identity} as the active session -- the same step
     * {@link #login} takes after the device flow succeeds. Package-visible
     * (rather than private) so the GUI's login dialog can finish the same
     * flow it drives by hand (request code / poll / fetch identity) with
     * this one identical, already-tested last step, instead of a second
     * copy of this logic.
     */
    static void save(OAuthProvider.Identity identity) throws IOException {
        Properties p = new Properties();
        p.setProperty("provider", identity.provider());
        p.setProperty("id", identity.id());
        if (identity.email() != null) {
            p.setProperty("email", identity.email());
        }
        if (identity.displayName() != null) {
            p.setProperty("displayName", identity.displayName());
        }
        p.setProperty("loggedInAt", Instant.now().toString());

        Path f = file();
        Path parent = f.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream out = Files.newOutputStream(f)) {
            p.store(out, "todo-cli login session -- see 'todo auth status' / 'todo auth logout'");
        }
        FilePermissions.restrictToOwner(f);
    }

    /** "Name/email/id (Provider)" -- package-visible so the GUI can show the identical wording {@link #login} and {@link #statusText} print. */
    static String describe(OAuthProvider.Identity identity) {
        String who = identity.displayName() != null ? identity.displayName()
                : identity.email() != null ? identity.email()
                : identity.id();
        // identity.provider() is the lowercase storage key ("google"/"github");
        // OAuthProvider's own displayName() has the correct brand capitalization
        // ("GitHub", not a naive capitalize() producing "Github").
        return who + " (" + OAuthProvider.fromString(identity.provider()).displayName() + ")";
    }

    private static String shortHash(String id) {
        try {
            MessageDigest sha256 = MessageDigest.getInstance("SHA-256");
            byte[] digest = sha256.digest(id.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest).substring(0, 16);
        } catch (NoSuchAlgorithmException e) {
            // SHA-256 is guaranteed present on every standard JDK; this is unreachable in practice.
            throw new IllegalStateException(e);
        }
    }
}

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;

/**
 * The two identity providers {@code todo auth login} can use, and the
 * OAuth 2.0 Device Authorization Grant (RFC 8628) logic shared by both.
 *
 * Device flow -- rather than Authorization Code + a loopback redirect --
 * is deliberately chosen here even though this app does have a GUI with a
 * real browser available: it needs zero moving parts on this app's side
 * (no local HTTP server, no browser-launching, nothing listening on a
 * port), works identically whether invoked from the CLI or the GUI, and
 * degrades gracefully over SSH/in a container where there may be no
 * browser on the same machine at all -- the person can approve from their
 * phone. The tradeoff is a few seconds of manual "type this code in"
 * friction, which is fine for a one-time login.
 *
 * Only identity scopes are requested (who is this user), never anything
 * that could read/write the user's Calendar, Drive, repos, etc. -- see
 * {@link LegalText}. That keeps both providers out of any "sensitive/
 * restricted scope" review process, and keeps this feature's actual job
 * honest: telling two local users' task files apart, not cloud sync.
 */
public enum OAuthProvider {
    GOOGLE(
            "Google",
            "https://oauth2.googleapis.com/device/code",
            "https://oauth2.googleapis.com/token",
            "https://openidconnect.googleapis.com/v1/userinfo",
            "openid email profile",
            "auth.google.clientId",
            "auth.google.clientSecret",
            true),
    GITHUB(
            "GitHub",
            "https://github.com/login/device/code",
            "https://github.com/login/oauth/access_token",
            "https://api.github.com/user",
            "read:user",
            "auth.github.clientId",
            null,
            false);

    /** Standard RFC 8628 grant type string, identical for every provider that follows the spec. */
    private static final String DEVICE_GRANT_TYPE = "urn:ietf:params:oauth:grant-type:device_code";

    private final String displayName;
    private final String deviceEndpoint;
    private final String tokenEndpoint;
    private final String userInfoEndpoint;
    private final String scope;
    private final String clientIdKey;
    private final String clientSecretKey;
    private final boolean needsClientSecret;

    OAuthProvider(String displayName, String deviceEndpoint, String tokenEndpoint, String userInfoEndpoint,
            String scope, String clientIdKey, String clientSecretKey, boolean needsClientSecret) {
        this.displayName = displayName;
        this.deviceEndpoint = deviceEndpoint;
        this.tokenEndpoint = tokenEndpoint;
        this.userInfoEndpoint = userInfoEndpoint;
        this.scope = scope;
        this.clientIdKey = clientIdKey;
        this.clientSecretKey = clientSecretKey;
        this.needsClientSecret = needsClientSecret;
    }

    public String displayName() {
        return displayName;
    }

    /** The {@code todo config} key this provider's client id is read from. */
    public String clientIdConfigKey() {
        return clientIdKey;
    }

    /** The {@code todo config} key this provider's client secret is read from, or null if this provider needs none. */
    public String clientSecretConfigKey() {
        return clientSecretKey;
    }

    public boolean needsClientSecret() {
        return needsClientSecret;
    }

    public static OAuthProvider fromString(String text) {
        if (text != null) {
            for (OAuthProvider p : values()) {
                if (p.name().equalsIgnoreCase(text)) {
                    return p;
                }
            }
        }
        throw new IllegalArgumentException("Unknown provider '" + text + "'. Use 'google' or 'github'.");
    }

    // ---- device flow ----

    /** One step of RFC 8628: the device/user codes and where the user approves them. */
    public record DeviceCode(String deviceCode, String userCode, String verificationUri, int intervalSeconds,
            Instant expiresAt) {}

    /** The provider-agnostic identity this app actually cares about. */
    public record Identity(String provider, String id, String email, String displayName) {}

    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    /** Step 1: ask the provider for a device code + the user code to display. */
    public DeviceCode requestDeviceCode(String clientId) throws IOException, InterruptedException {
        Map<String, String> body = postForm(deviceEndpoint, Map.of("client_id", clientId, "scope", scope));
        requireNoError(body, "requesting a device code");
        String verificationUri = body.getOrDefault("verification_uri", body.get("verification_url"));
        int interval = parseIntOr(body.get("interval"), 5);
        int expiresIn = parseIntOr(body.get("expires_in"), 900);
        return new DeviceCode(
                require(body, "device_code"),
                require(body, "user_code"),
                require(verificationUri, "verification_uri"),
                interval,
                Instant.now().plusSeconds(expiresIn));
    }

    /**
     * Step 2: poll the token endpoint until the user has approved (or
     * denied, or the code expires). Blocks the calling thread, sleeping
     * {@code interval} seconds between attempts, honoring the provider's
     * own backoff requests ({@code slow_down}) along the way.
     *
     * @return the raw access token on success
     */
    public String pollForToken(String clientId, String clientSecret, DeviceCode code) throws IOException, InterruptedException {
        int interval = code.intervalSeconds();
        while (true) {
            if (Instant.now().isAfter(code.expiresAt())) {
                throw new AuthException("The login code expired before it was approved. Run 'todo auth login' again.");
            }
            Thread.sleep(Duration.ofSeconds(interval).toMillis());

            Map<String, String> form = new java.util.LinkedHashMap<>();
            form.put("client_id", clientId);
            if (needsClientSecret) {
                form.put("client_secret", clientSecret);
            }
            form.put("device_code", code.deviceCode());
            form.put("grant_type", DEVICE_GRANT_TYPE);

            Map<String, String> body = postForm(tokenEndpoint, form);
            String error = body.get("error");
            if (error == null) {
                return require(body, "access_token");
            }
            switch (error) {
                case "authorization_pending":
                    continue; // user hasn't approved yet -- keep polling
                case "slow_down":
                    interval += 5; // provider is asking us to back off
                    continue;
                case "access_denied":
                    throw new AuthException("Login was denied.");
                case "expired_token":
                    throw new AuthException("The login code expired before it was approved. Run 'todo auth login' again.");
                default:
                    throw new AuthException(displayName + " rejected the login (" + error + ").");
            }
        }
    }

    /** Step 3: look up who actually logged in, from the access token the previous step returned. */
    public Identity fetchIdentity(String accessToken) throws IOException, InterruptedException {
        HttpRequest.Builder req = HttpRequest.newBuilder(URI.create(userInfoEndpoint))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("User-Agent", "todo-cli")
                .GET();
        // GitHub's REST API expects the older "token" auth scheme for an
        // OAuth App's access token; Google (and most OIDC providers) use
        // the standard "Bearer" scheme.
        req.header("Authorization", (this == GITHUB ? "token " : "Bearer ") + accessToken);

        HttpResponse<String> resp = HTTP.send(req.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        if (resp.statusCode() / 100 != 2) {
            throw new AuthException("Could not fetch your " + displayName + " profile (HTTP " + resp.statusCode() + ").");
        }
        Map<String, String> fields = Json.parseFlatObject(resp.body());

        if (this == GOOGLE) {
            return new Identity("google", require(fields, "sub"), fields.get("email"),
                    fields.getOrDefault("name", fields.get("email")));
        } else {
            return new Identity("github", require(fields, "id"), fields.get("email"),
                    fields.getOrDefault("login", "github-user"));
        }
    }

    // ---- shared HTTP/form helpers ----

    private static Map<String, String> postForm(String url, Map<String, String> fields) throws IOException, InterruptedException {
        StringBuilder body = new StringBuilder();
        for (Map.Entry<String, String> e : fields.entrySet()) {
            if (body.length() > 0) {
                body.append('&');
            }
            body.append(urlEncode(e.getKey())).append('=').append(urlEncode(e.getValue()));
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .header("Content-Type", "application/x-www-form-urlencoded; charset=utf-8")
                .POST(HttpRequest.BodyPublishers.ofString(body.toString(), StandardCharsets.UTF_8))
                .build();
        HttpResponse<String> resp = HTTP.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        try {
            return Json.parseFlatObject(resp.body());
        } catch (IllegalArgumentException e) {
            throw new AuthException("Unexpected response from the server (HTTP " + resp.statusCode() + ").");
        }
    }

    private static void requireNoError(Map<String, String> body, String doingWhat) {
        String error = body.get("error");
        if (error != null) {
            String desc = body.get("error_description");
            throw new AuthException("Error " + doingWhat + ": " + error + (desc != null ? " (" + desc + ")" : ""));
        }
    }

    private static String require(Map<String, String> body, String key) {
        String v = body.get(key);
        return require(v, key);
    }

    private static String require(String v, String key) {
        if (v == null) {
            throw new AuthException("Missing expected field '" + key + "' in the provider's response.");
        }
        return v;
    }

    private static int parseIntOr(String s, int fallback) {
        try {
            return s == null ? fallback : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String urlEncode(String s) {
        return java.net.URLEncoder.encode(s, StandardCharsets.UTF_8);
    }

    /** An OAuth/device-flow failure meant to be shown to the user as-is (message is already a complete sentence). */
    public static final class AuthException extends RuntimeException {
        public AuthException(String message) {
            super(message);
        }
    }
}

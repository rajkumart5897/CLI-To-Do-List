/**
 * A minimal, hand-rolled JSON writer for flat objects of strings, numbers,
 * booleans, and nulls. Kept intentionally tiny (no third-party dependency)
 * so the app stays a single, fast-starting, self-contained CLI.
 */
public final class Json {
    private Json() {}

    /**
     * Builds a compact JSON object string from alternating key/value
     * arguments, e.g. {@code Json.object("id", 1, "done", false)} produces
     * {@code {"id":1,"done":false}}. Values may be String, Number, Boolean,
     * or null; anything else is converted via toString() and quoted.
     */
    public static String object(Object... keysAndValues) {
        if (keysAndValues.length % 2 != 0) {
            throw new IllegalArgumentException("Json.object requires an even number of arguments");
        }
        StringBuilder sb = new StringBuilder("{");
        for (int i = 0; i < keysAndValues.length; i += 2) {
            if (i > 0) {
                sb.append(',');
            }
            String key = String.valueOf(keysAndValues[i]);
            sb.append('"').append(escape(key)).append("\":").append(value(keysAndValues[i + 1]));
        }
        return sb.append('}').toString();
    }

    private static String value(Object v) {
        if (v == null) {
            return "null";
        }
        if (v instanceof Number || v instanceof Boolean) {
            return v.toString();
        }
        return "\"" + escape(v.toString()) + "\"";
    }

    /** Escapes a string for safe inclusion inside JSON double quotes. */
    public static String escape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"': sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
            }
        }
        return sb.toString();
    }
}

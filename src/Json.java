import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A minimal, hand-rolled JSON reader/writer for flat objects of strings,
 * numbers, booleans, and nulls. Kept intentionally tiny (no third-party
 * dependency) so the app stays a single, fast-starting, self-contained CLI.
 *
 * The reader ({@link #parseFlatObject}) is deliberately narrow: it's built
 * for OAuth provider responses (device-code, token, userinfo/user-profile),
 * which are one level of scalar fields. It correctly walks past nested
 * objects/arrays it doesn't care about (so an unexpected nested field in a
 * provider's response can't break parsing) but doesn't recurse into them --
 * this app never needs a field from inside one.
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

    // ---- flat-object parsing ----

    /**
     * Parses a JSON object's top-level scalar fields (string/number/
     * boolean/null) into a String-valued map, in document order. A
     * nested object or array value is skipped (not recursed into, not
     * included in the result) rather than rejected, since callers only
     * ever look up a handful of known top-level field names and a
     * provider is free to add fields we don't ask for.
     *
     * @throws IllegalArgumentException if the text isn't a well-formed
     *     JSON object (not valid JSON at all, or valid JSON but not an
     *     object at the top level, e.g. an array or a bare string)
     */
    public static Map<String, String> parseFlatObject(String text) {
        Parser p = new Parser(text);
        p.skipWs();
        p.expect('{');
        Map<String, String> result = new LinkedHashMap<>();
        p.skipWs();
        if (p.peek() == '}') {
            p.pos++;
            return result;
        }
        while (true) {
            p.skipWs();
            String key = p.parseString();
            p.skipWs();
            p.expect(':');
            p.skipWs();
            char c = p.peek();
            if (c == '"') {
                result.put(key, p.parseString());
            } else if (c == '{' || c == '[') {
                p.skipValue();
            } else {
                String literal = p.parseBareLiteral();
                // JSON's bare `null` becomes an actual Java null in the map
                // (still present via containsKey, but safe to compare with
                // == null) rather than the 4-character string "null",
                // which a caller could otherwise mistake for real data.
                result.put(key, "null".equals(literal) ? null : literal);
            }
            p.skipWs();
            char next = p.next();
            if (next == ',') {
                continue;
            }
            if (next == '}') {
                break;
            }
            throw new IllegalArgumentException("Malformed JSON at position " + (p.pos - 1));
        }
        return result;
    }

    private static final class Parser {
        final String s;
        int pos;

        Parser(String s) {
            this.s = s;
        }

        char peek() {
            if (pos >= s.length()) {
                throw new IllegalArgumentException("Unexpected end of JSON input");
            }
            return s.charAt(pos);
        }

        char next() {
            char c = peek();
            pos++;
            return c;
        }

        void expect(char c) {
            if (next() != c) {
                throw new IllegalArgumentException("Expected '" + c + "' at position " + (pos - 1));
            }
        }

        void skipWs() {
            while (pos < s.length() && Character.isWhitespace(s.charAt(pos))) {
                pos++;
            }
        }

        /** Reads a JSON string literal (the opening quote must be the current character) and unescapes it. */
        String parseString() {
            expect('"');
            StringBuilder sb = new StringBuilder();
            while (true) {
                char c = next();
                if (c == '"') {
                    return sb.toString();
                }
                if (c == '\\') {
                    char esc = next();
                    switch (esc) {
                        case '"': sb.append('"'); break;
                        case '\\': sb.append('\\'); break;
                        case '/': sb.append('/'); break;
                        case 'n': sb.append('\n'); break;
                        case 't': sb.append('\t'); break;
                        case 'r': sb.append('\r'); break;
                        case 'b': sb.append('\b'); break;
                        case 'f': sb.append('\f'); break;
                        case 'u':
                            String hex = s.substring(pos, pos + 4);
                            sb.append((char) Integer.parseInt(hex, 16));
                            pos += 4;
                            break;
                        default:
                            throw new IllegalArgumentException("Bad escape '\\" + esc + "' at position " + (pos - 1));
                    }
                } else {
                    sb.append(c);
                }
            }
        }

        /** Reads a bare literal (number, true, false, null) up to the next ',' or '}'/']' at this depth. */
        String parseBareLiteral() {
            int start = pos;
            while (pos < s.length() && s.charAt(pos) != ',' && s.charAt(pos) != '}' && s.charAt(pos) != ']') {
                pos++;
            }
            return s.substring(start, pos).trim();
        }

        /** Skips one complete value (object, array, string, or bare literal), honoring strings' own braces/brackets. */
        void skipValue() {
            char c = peek();
            if (c == '"') {
                parseString();
            } else if (c == '{' || c == '[') {
                char open = next();
                char close = open == '{' ? '}' : ']';
                int depth = 1;
                while (depth > 0) {
                    char ch = next();
                    if (ch == '"') {
                        pos--;
                        parseString();
                    } else if (ch == open) {
                        depth++;
                    } else if (ch == close) {
                        depth--;
                    }
                }
            } else {
                parseBareLiteral();
            }
        }
    }
}

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A small, dependency-free Markdown-to-terminal renderer for task notes.
 *
 * Ported from and inspired by ARKlight's own vendored CLI Markdown renderer
 * (arklight/cli/mdrender.py, on the project's "alpha" branch:
 * github.com/ARKlight-Ecosystem/ARKlight). ARKlight writes it to render its
 * own docs on an ANSI-capable terminal; this todo app only ever shows short
 * task notes, so the pipe-table support from the original isn't ported here
 * -- everything else (headings, bold/italic, inline code, links,
 * blockquotes, bullet/numbered lists, horizontal rules, word-wrapping) is.
 *
 * One deliberate difference from the original: ARKlight's render_markdown
 * returns the input completely unchanged when color=false, since its only
 * caller already knows it's writing to an ANSI terminal and only turns
 * color off for genuinely non-ANSI output (a pipe, a file). A todo note is
 * just as likely to be read with --no-color, with NO_COLOR set, or piped
 * to a pager/file, so here "no color" still means "nicely formatted" --
 * headings, bullets, and quote markers are kept, and emphasis markup
 * (bold/italic/code markers) is stripped rather than left as literal
 * punctuation. Only the ANSI escape codes themselves are conditional on
 * {@code color}.
 */
public final class MarkdownRenderer {
    private MarkdownRenderer() {}

    private static final int DEFAULT_WIDTH = 80;
    private static final int MIN_WIDTH = 20;

    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String DIM = "\u001B[2m";
    private static final String ITALIC = "\u001B[3m";
    private static final String UNDERLINE = "\u001B[4m";

    // Same small, cohesive accent palette as the ARKlight original: one
    // warm clay/terracotta tone plus neutral greys, legible on light or
    // dark terminal backgrounds, rather than a rainbow of per-level hues.
    private static final String[] HEADING_COLORS = {
            null,                             // unused (headings are #1-6)
            "\u001B[1;38;2;204;120;92m",      // H1 -- bold clay
            "\u001B[1;38;2;196;148;107m",     // H2 -- bold warm tan
            "\u001B[1;38;2;166;151;128m",     // H3 -- bold muted taupe
    };
    private static final String HEADING_DEFAULT_COLOR = "\u001B[1;38;2;140;140;140m"; // H4+
    private static final String CODE_COLOR = "\u001B[38;2;214;163;115m";
    private static final String QUOTE_COLOR = "\u001B[2;38;2;153;145;133m";
    private static final String RULE_COLOR = "\u001B[2m";
    private static final String LINK_URL_COLOR = "\u001B[2;4;38;2;204;120;92m";
    private static final String BULLET_COLOR = "\u001B[38;2;204;120;92m";

    private static final Pattern ATX_HEADING = Pattern.compile("^(#{1,6})\\s+(.*?)\\s*#*\\s*$");
    private static final Pattern FENCE = Pattern.compile("^(\\s*)(```|~~~)");
    private static final Pattern HRULE = Pattern.compile("^\\s*([-*_=])(?:\\s*\\1){2,}\\s*$");
    private static final Pattern BLOCKQUOTE = Pattern.compile("^(\\s*)>\\s?(.*)$");
    private static final Pattern BULLET = Pattern.compile("^(\\s*)([-*+])(\\s+)(.*)$");
    private static final Pattern NUMBERED = Pattern.compile("^(\\s*)(\\d+[.)])(\\s+)(.*)$");

    private static final Pattern INLINE_CODE = Pattern.compile("`([^`]+)`");
    private static final Pattern LINK = Pattern.compile("\\[([^]]+)]\\(([^)]+)\\)");
    private static final Pattern BOLD_RE = Pattern.compile("(\\*\\*|__)(?!\\s)(.+?)(?<!\\s)\\1");
    private static final Pattern ITALIC_RE = Pattern.compile(
            "(?<!\\*)\\*(?!\\*)(?!\\s)([^*]+?)(?<!\\s)\\*(?!\\*)|(?<!_)_(?!_)(?!\\s)([^_]+?)(?<!\\s)_(?!_)");
    private static final Pattern PLACEHOLDER = Pattern.compile("\u0000(\\d+)\u0000");
    private static final Pattern ANSI_ESCAPE = Pattern.compile("\u001B\\[[0-9;]*m");

    // ---- color/width resolution ----

    /**
     * True if FORCE_COLOR is set (wins outright), false if NO_COLOR is set
     * (to anything, including empty -- https://no-color.org), otherwise
     * null to mean "defer to whether stdout is a real terminal", the same
     * precedence `git --color=auto`/ripgrep/ARKlight's own `supports_color`
     * all use.
     */
    public static Boolean colorFromEnvironment() {
        String force = System.getenv("FORCE_COLOR");
        if (force != null && !force.isEmpty()) {
            return Boolean.TRUE;
        }
        if (System.getenv("NO_COLOR") != null) {
            return Boolean.FALSE;
        }
        return null;
    }

    /** The column width to wrap to: $COLUMNS if set and sane, else 80, floored at 20. */
    public static int terminalWidth() {
        String cols = System.getenv("COLUMNS");
        if (cols != null) {
            try {
                return Math.max(Integer.parseInt(cols.trim()), MIN_WIDTH);
            } catch (NumberFormatException ignored) {
                // fall through to the default below
            }
        }
        return DEFAULT_WIDTH;
    }

    // ---- public entry point ----

    public static String render(String text, boolean color) {
        return render(text, color, terminalWidth());
    }

    /**
     * Renders {@code text} (Markdown) for terminal display, line by line.
     * With {@code color=true}, headings/bullets/quotes/code get ANSI
     * styling; with {@code color=false}, the same structure is kept
     * (headings, bullet markers, quote bars, wrapping) but with emphasis
     * markup stripped instead of colored, and no escape codes at all --
     * see the class doc for why this differs from the ARKlight original.
     */
    public static String render(String text, boolean color, int width) {
        width = Math.max(width, MIN_WIDTH);
        String[] lines = text.split("\n", -1);
        List<String> out = new ArrayList<>();

        boolean inFence = false;
        String fenceMarker = "";
        String fenceIndent = "";

        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];

            Matcher fenceMatch = FENCE.matcher(line);
            if (fenceMatch.find()) {
                String indent = fenceMatch.group(1);
                String marker = fenceMatch.group(2);
                if (!inFence) {
                    inFence = true;
                    fenceMarker = marker;
                    fenceIndent = indent;
                } else if (marker.equals(fenceMarker) && indent.equals(fenceIndent)) {
                    inFence = false;
                }
                out.add(color ? DIM + line + RESET : line);
                continue;
            }

            if (inFence) {
                out.add(color ? CODE_COLOR + line + RESET : line);
                continue;
            }

            if (line.strip().isEmpty()) {
                out.add(line);
                continue;
            }

            Matcher heading = ATX_HEADING.matcher(line);
            if (heading.matches()) {
                int level = heading.group(1).length();
                String title = heading.group(2);
                renderHeading(out, level, title, color, width);
                continue;
            }

            if (HRULE.matcher(line).matches()) {
                String rule = "─".repeat(width);
                out.add(color ? RULE_COLOR + rule + RESET : rule);
                continue;
            }

            Matcher quote = BLOCKQUOTE.matcher(line);
            if (quote.matches()) {
                String indent = quote.group(1);
                String body = quote.group(2);
                renderPrefixed(out, indent, "│ ", color ? QUOTE_COLOR : null, body, color, width);
                continue;
            }

            Matcher bullet = BULLET.matcher(line);
            if (bullet.matches()) {
                String indent = bullet.group(1);
                String gap = bullet.group(3);
                String body = bullet.group(4);
                renderMarkedLine(out, indent, "•", gap, color ? BULLET_COLOR : null, body, color, width);
                continue;
            }

            Matcher numbered = NUMBERED.matcher(line);
            if (numbered.matches()) {
                String indent = numbered.group(1);
                String marker = numbered.group(2);
                String gap = numbered.group(3);
                String body = numbered.group(4);
                renderMarkedLine(out, indent, marker, gap, color ? BULLET_COLOR : null, body, color, width);
                continue;
            }

            for (String wrapped : wrapText(styleInline(line, color), width)) {
                out.add(wrapped);
            }
        }

        return String.join("\n", out);
    }

    // ---- block renderers ----

    private static void renderHeading(List<String> out, int level, String title, boolean color, int width) {
        if (color) {
            String colorCode = level <= HEADING_COLORS.length - 1 && HEADING_COLORS[level] != null
                    ? HEADING_COLORS[level] : HEADING_DEFAULT_COLOR;
            String prefix = "#".repeat(level) + " ";
            String styledTitle = title.isEmpty() ? "" : styleInline(title, true);
            List<String> wrapped = title.isEmpty()
                    ? List.of("") : wrapText(styledTitle, Math.max(width - prefix.length(), 10));
            out.add(colorCode + prefix + wrapped.get(0) + RESET);
            String indent = " ".repeat(prefix.length());
            for (int i = 1; i < wrapped.size(); i++) {
                out.add(colorCode + indent + wrapped.get(i) + RESET);
            }
            return;
        }
        // Plain mode: no leading "#"s left in as literal punctuation.
        // Level 1/2 get an underline rule (title, then a matching line of
        // "="/"-") the way a person would write it by hand; level 3+ just
        // gets a ">>" marker, since a rule under every sub-heading would
        // get noisy in a short task note.
        String plainTitle = title.isEmpty() ? "" : styleInline(title, false);
        if (level == 1) {
            out.add(plainTitle.toUpperCase());
            out.add("=".repeat(Math.max(plainTitle.length(), 1)));
        } else if (level == 2) {
            out.add(plainTitle);
            out.add("-".repeat(Math.max(plainTitle.length(), 1)));
        } else {
            out.add(">".repeat(level - 2) + " " + plainTitle);
        }
    }

    /** Blockquotes: a left bar (colored or not) followed by wrapped, styled body text. */
    private static void renderPrefixed(List<String> out, String indent, String marker, String markerColor,
                                        String body, boolean color, int width) {
        String styledBody = body.isEmpty() ? "" : styleInline(body, color);
        List<String> wrapped = body.isEmpty()
                ? List.of("") : wrapText(styledBody, Math.max(width - indent.length() - marker.length(), 10));
        String coloredMarker = markerColor != null ? markerColor + indent + marker : indent + marker;
        String tail = markerColor != null ? RESET : "";
        out.add(coloredMarker + wrapped.get(0) + tail);
        for (int i = 1; i < wrapped.size(); i++) {
            out.add(coloredMarker + wrapped.get(i) + tail);
        }
    }

    /** Bullet/numbered list items: a marker, a gap, then wrapped, styled body text. */
    private static void renderMarkedLine(List<String> out, String indent, String marker, String gap,
                                          String markerColor, String body, boolean color, int width) {
        int prefixWidth = indent.length() + marker.length() + gap.length();
        String styledBody = body.isEmpty() ? "" : styleInline(body, color);
        List<String> wrapped = body.isEmpty()
                ? List.of("") : wrapText(styledBody, Math.max(width - prefixWidth, 10));
        String styledMarker = markerColor != null ? markerColor + marker + RESET : marker;
        out.add(indent + styledMarker + gap + wrapped.get(0));
        String contIndent = " ".repeat(prefixWidth);
        for (int i = 1; i < wrapped.size(); i++) {
            out.add(contIndent + wrapped.get(i));
        }
    }

    // ---- inline styling ----

    /**
     * Applies inline styling (bold, italic, code spans, links) to one
     * already-extracted line of Markdown prose. Code spans are stashed
     * behind a placeholder before bold/italic run, so markers *inside* a
     * backticked span (e.g. `` `**not bold**` ``) are never mistaken for
     * emphasis -- the placeholder is restored, already rendered, last.
     * With {@code color=false} this still removes all the markup; it just
     * renders each span as plain text instead of wrapping it in ANSI.
     */
    public static String styleInline(String text, boolean color) {
        List<String> placeholders = new ArrayList<>();

        text = replaceAll(INLINE_CODE, text, m -> {
            String rendered = color ? CODE_COLOR + m.group(1) + RESET : m.group(1);
            placeholders.add(rendered);
            return "\u0000" + (placeholders.size() - 1) + "\u0000";
        });

        text = replaceAll(LINK, text, m -> color
                ? UNDERLINE + m.group(1) + RESET + " " + LINK_URL_COLOR + "(" + m.group(2) + ")" + RESET
                : m.group(1) + " (" + m.group(2) + ")");

        text = replaceAll(BOLD_RE, text, m -> color ? BOLD + m.group(2) + RESET : m.group(2));

        text = replaceAll(ITALIC_RE, text, m -> {
            String inner = m.group(1) != null ? m.group(1) : m.group(2);
            return color ? ITALIC + inner + RESET : inner;
        });

        Matcher ph = PLACEHOLDER.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (ph.find()) {
            ph.appendReplacement(sb, Matcher.quoteReplacement(placeholders.get(Integer.parseInt(ph.group(1)))));
        }
        ph.appendTail(sb);
        return sb.toString();
    }

    private static String replaceAll(Pattern pattern, String text, Function<Matcher, String> renderer) {
        Matcher m = pattern.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, Matcher.quoteReplacement(renderer.apply(m)));
        }
        m.appendTail(sb);
        return sb.toString();
    }

    // ---- wrapping ----

    /**
     * On-screen column width of (possibly already-styled) text: ANSI SGR
     * codes are zero-width. Public so other renderers in this app (e.g.
     * Main's bordered task table) can size/pad columns of already-styled
     * cells correctly, the same way this class does for headings/quotes/
     * lists internally.
     */
    public static int visibleLength(String text) {
        return ANSI_ESCAPE.matcher(text).replaceAll("").length();
    }

    /**
     * Word-wraps one logical line of already inline-styled text to
     * {@code width} visible columns. Operates on the *styled* text (after
     * {@code styleInline}), so a wrap boundary only ever falls between
     * whole rendered words, never through raw {@code [}/{@code *} syntax.
     * Long tokens are never force-broken -- this is prose, not a fixed
     * column. An all-whitespace/empty input always yields one empty line.
     */
    private static List<String> wrapText(String text, int width) {
        width = Math.max(width, 1);
        String[] tokens = text.strip().split("\\s+");
        if (tokens.length == 1 && tokens[0].isEmpty()) {
            return List.of("");
        }
        List<String> lines = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        int currentLen = 0;
        for (String token : tokens) {
            int tokLen = visibleLength(token);
            if (current.length() == 0) {
                current.append(token);
                currentLen = tokLen;
            } else if (currentLen + 1 + tokLen <= width) {
                current.append(' ').append(token);
                currentLen += 1 + tokLen;
            } else {
                lines.add(current.toString());
                current = new StringBuilder(token);
                currentLen = tokLen;
            }
        }
        if (current.length() > 0) {
            lines.add(current.toString());
        }
        return closeAnsiAcrossLines(lines);
    }

    /**
     * Makes each wrapped line independently valid ANSI. A style opened on
     * one line but not yet closed when a wrap boundary falls in the
     * middle of it (a multi-word bold span split across two lines) would
     * otherwise bleed its formatting onto whatever follows; this closes
     * it at the end of that line and reopens it at the start of the next.
     */
    private static List<String> closeAnsiAcrossLines(List<String> lines) {
        List<String> active = new ArrayList<>();
        List<String> out = new ArrayList<>();
        for (String line : lines) {
            StringBuilder prefix = new StringBuilder();
            for (String code : active) {
                prefix.append(code);
            }
            Matcher m = ANSI_ESCAPE.matcher(line);
            while (m.find()) {
                String code = m.group();
                if (code.equals(RESET)) {
                    active = new ArrayList<>();
                } else {
                    active = new ArrayList<>(active);
                    active.add(code);
                }
            }
            out.add(prefix + line + (active.isEmpty() ? "" : RESET));
        }
        return out;
    }
}

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * CLI To-Do List
 *
 * Usage:
 *   todo add "<name>" [-p|--priority high|medium|low] [-d|--due yyyy-MM-dd]
 *   todo list [-a|--all | -p|--pending | -c|--completed] [--sort priority|due|created]
 *   todo done <id>
 *   todo undone <id>
 *   todo rm <id>
 *   todo edit <id> [-n|--name "<new name>"] [-p|--priority high|medium|low]
 *                   [-d|--due yyyy-MM-dd] [--no-due]
 *                   [-m|--notes "<markdown>"] [--no-notes]
 *   todo show <id>
 *   todo clear [--done]
 *   todo config get|set|unset|list [<key>] [<value>]
 *   todo auth login <google|github> | logout | status
 *   todo privacy
 *   todo terms
 *   todo gui
 *   todo help
 *
 * Global flags:
 *   --no-color   disable ANSI colored output
 *   --json       emit machine-readable JSON (one object per line) instead
 *                of human-oriented text
 *
 * Output also auto-adapts to its environment: when stdout is a real
 * terminal, `list` prints a colored table; when it's piped or redirected
 * (e.g. `todo list | grep ...`), it instead prints clean, line-delimited,
 * tab-separated text with no color codes or header row, so the output
 * composes naturally with grep/awk/git-hooks/other tools.
 *
 * A task's `notes` field holds free-form Markdown, shown by `todo show
 * <id>` through {@link MarkdownRenderer} (ported from ARKlight's own CLI
 * Markdown renderer). It looks good either way: with color (a real,
 * ANSI-capable terminal, `--no-color` not given, `NO_COLOR` unset) it's
 * styled; otherwise it's still cleanly formatted -- headings, bullets,
 * and quote markers kept, `**`/`_`/`` ` `` markup stripped rather than
 * left as literal punctuation -- just without escape codes. `FORCE_COLOR`
 * and `NO_COLOR` (https://no-color.org) are both honored for notes
 * rendering, same precedence as `git`/`ripgrep`.
 */
public class Main {
    private static boolean colorEnabled = true;
    private static boolean jsonOutput = false;

    public static void main(String[] args) {
        // Force UTF-8 regardless of the platform's default charset/locale
        // (a minimal/POSIX-locale container is a real case, not just a
        // theoretical one) so MarkdownRenderer's box-drawing/bullet
        // characters (─, │, •) always print correctly instead of as '?'.
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        args = stripGlobalFlags(args);

        if (args.length == 0) {
            printHelp();
            return;
        }

        String command = args[0].toLowerCase();
        String[] rest = java.util.Arrays.copyOfRange(args, 1, args.length);

        if (command.equals("gui")) {
            // The GUI owns its own TaskBoard/TaskStorage lifecycle (it loads
            // at startup and saves after every change), so it's handled
            // separately from the load-command-save cycle the CLI uses below.
            TodoGui.launch();
            return;
        }

        // config/auth/privacy/terms don't touch the task list at all, so
        // they're handled before TaskStorage/TaskBoard are even created,
        // the same way 'gui' is above.
        if (command.equals("config")) {
            int exitCode;
            try {
                exitCode = cmdConfig(rest);
            } catch (IllegalArgumentException e) {
                System.err.println("Error: " + e.getMessage());
                exitCode = 1;
            } catch (IOException e) {
                System.err.println("Error: could not save config (" + e.getMessage() + ")");
                exitCode = 1;
            }
            if (exitCode != 0) {
                System.exit(exitCode);
            }
            return;
        }
        if (command.equals("auth")) {
            int exitCode = cmdAuth(rest);
            if (exitCode != 0) {
                System.exit(exitCode);
            }
            return;
        }
        if (command.equals("privacy")) {
            System.out.println(LegalText.PRIVACY);
            return;
        }
        if (command.equals("terms")) {
            System.out.println(LegalText.TERMS);
            return;
        }

        // Which file tasks are read from/saved to depends on whether
        // 'todo auth login' has been run -- AuthSession.currentTaskFile()
        // falls back to TaskStorage.defaultLocation() when nobody is
        // logged in, so this is a no-op for the common, anonymous case.
        TaskStorage storage = new TaskStorage(AuthSession.currentTaskFile());
        TaskBoard board = new TaskBoard(storage);

        try {
            board.load();
        } catch (IOException e) {
            System.err.println("Warning: could not read saved tasks (" + e.getMessage() + "). Starting fresh.");
        }

        int exitCode = 0;
        try {
            switch (command) {
                case "add":
                    exitCode = cmdAdd(board, rest);
                    break;
                case "list":
                case "ls":
                    exitCode = cmdList(board, rest);
                    break;
                case "done":
                case "complete":
                    exitCode = cmdDone(board, rest, true);
                    break;
                case "undone":
                case "reopen":
                    exitCode = cmdDone(board, rest, false);
                    break;
                case "rm":
                case "remove":
                case "delete":
                    exitCode = cmdRemove(board, rest);
                    break;
                case "edit":
                    exitCode = cmdEdit(board, rest);
                    break;
                case "show":
                    exitCode = cmdShow(board, rest);
                    break;
                case "clear":
                    exitCode = cmdClear(board, rest);
                    break;
                case "help":
                case "-h":
                case "--help":
                    printHelp();
                    break;
                case "version":
                case "--version":
                    System.out.println("todo (CLI-To-Do-List) version 2.2.0");
                    break;
                default:
                    System.err.println("Unknown command: '" + command + "'");
                    printHelp();
                    exitCode = 1;
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
            exitCode = 1;
        } catch (IOException e) {
            System.err.println("Error: could not read input (" + e.getMessage() + ")");
            exitCode = 1;
        }

        if (exitCode == 0) {
            try {
                board.save();
            } catch (IOException e) {
                System.err.println("Warning: could not save tasks (" + e.getMessage() + ")");
                exitCode = 1;
            }
        }

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }

    // ---- commands ----

    private static int cmdAdd(TaskBoard board, String[] args) throws IOException {
        String name = null;
        Priority priority = Priority.NONE;
        LocalDate due = null;
        String notes = null;

        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (isFlag(a, "-p", "--priority")) {
                priority = Priority.fromString(requireValue(args, ++i, "--priority"));
            } else if (isFlag(a, "-d", "--due")) {
                due = parseDate(requireValue(args, ++i, "--due"));
            } else if (isFlag(a, "-m", "--notes")) {
                notes = requireValue(args, ++i, "--notes");
            } else if (name == null) {
                name = a;
            } else {
                name = name + " " + a; // allow unquoted multi-word names
            }
        }

        // One task name per line, taken either from the command line or,
        // when no name was given on the command line, from stdin. This lets
        // the command compose with other tools, e.g.:
        //   echo "Buy milk" | todo add -p medium
        //   cat tasks.txt | todo add          # one task per line in the file
        List<String> names = new ArrayList<>();
        if (name != null && !name.isBlank()) {
            names.add(name);
        } else if (!isTty()) {
            names.addAll(readLinesFromStdin());
        }

        if (names.isEmpty()) {
            System.err.println("Usage: todo add \"<task name>\" [-p priority] [-d due-date] [-m notes]");
            System.err.println("       or pipe one task name per line via stdin, e.g. echo \"Buy milk\" | todo add");
            return 1;
        }

        for (String n : names) {
            Task task = board.addTask(n, priority, due, notes);
            if (jsonOutput) {
                System.out.println(task.toJson());
            } else {
                // "Added" and the styled name are independent spans, not
                // nested, for the same reason list/show keep theirs
                // independent: a style inside the name carries its own
                // RESET, which would cut an outer span short otherwise.
                System.out.println(color("32", "Added") + " task #" + task.getId() + ": "
                        + MarkdownRenderer.styleInline(task.getName(), shouldColorize()));
            }
        }
        return 0;
    }

    private static List<String> readLinesFromStdin() throws IOException {
        List<String> lines = new ArrayList<>();
        BufferedReader reader = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));
        String line;
        while ((line = reader.readLine()) != null) {
            if (!line.isBlank()) {
                lines.add(line.trim());
            }
        }
        return lines;
    }

    private static int cmdList(TaskBoard board, String[] args) {
        TaskBoard.Filter filter = TaskBoard.Filter.ALL;
        TaskBoard.Sort sort = TaskBoard.Sort.NONE;

        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (isFlag(a, "-a", "--all")) {
                filter = TaskBoard.Filter.ALL;
            } else if (isFlag(a, "-p", "--pending")) {
                filter = TaskBoard.Filter.PENDING;
            } else if (isFlag(a, "-c", "--completed")) {
                filter = TaskBoard.Filter.DONE;
            } else if (isFlag(a, null, "--sort")) {
                String val = requireValue(args, ++i, "--sort").toLowerCase();
                switch (val) {
                    case "priority": sort = TaskBoard.Sort.PRIORITY; break;
                    case "due": sort = TaskBoard.Sort.DUE; break;
                    case "created": sort = TaskBoard.Sort.CREATED; break;
                    default:
                        throw new IllegalArgumentException("Unknown sort key '" + val + "'. Use priority, due, or created.");
                }
            } else {
                throw new IllegalArgumentException("Unknown option '" + a + "' for list.");
            }
        }

        List<Task> tasks = board.getTasks(filter, sort);

        if (jsonOutput) {
            // JSON Lines: one compact JSON object per task, nothing else.
            // Empty output on an empty list is intentional and parses cleanly.
            for (Task t : tasks) {
                System.out.println(t.toJson());
            }
            return 0;
        }

        if (!isTty()) {
            // Piped/redirected: plain, tab-separated, line-delimited text
            // with no header and no ANSI color, so it's easy for other
            // tools (cut/awk/grep, git hooks, etc.) to consume.
            DateTimeFormatter isoFmt = DateTimeFormatter.ISO_LOCAL_DATE;
            for (Task t : tasks) {
                String due = t.getDueDate() == null ? "" : t.getDueDate().format(isoFmt);
                System.out.println(String.join("\t",
                        Integer.toString(t.getId()),
                        Boolean.toString(t.getIsDone()),
                        t.getPriority().name(),
                        due,
                        t.getName()));
            }
            return 0;
        }

        if (tasks.isEmpty()) {
            System.out.println("No tasks to show.");
            return 0;
        }

        // Same FORCE_COLOR/NO_COLOR-aware resolution `show` uses for notes,
        // so both commands treat color the same way.
        boolean useColor = shouldColorize();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        List<String[]> rows = new ArrayList<>();
        for (Task t : tasks) {
            String check = t.getIsDone() ? color("32", "[x]") : color("90", "[ ]");
            String due = t.getDueDate() == null ? "-" : t.getDueDate().format(fmt);
            if (t.isOverdue()) {
                due = color("31", due + " (overdue)");
            }
            String priority = colorForPriority(t.getPriority());

            // A task's name can itself contain Markdown (bold/italic/inline
            // code/links): render those the same way `todo show` renders
            // notes, so "**call** mom" actually shows "call" in bold
            // instead of literal asterisks. A done task is rendered plain
            // (styleInline(..., false) is guaranteed to emit zero ANSI
            // codes) and then dimmed as a whole; a pending task's own
            // inline styling is applied directly -- nesting the two would
            // let an inner style's RESET cut the outer dim short.
            String name = t.getIsDone()
                    ? color("90", MarkdownRenderer.styleInline(t.getName(), false))
                    : MarkdownRenderer.styleInline(t.getName(), useColor);
            if (t.hasNotes()) {
                name = name + (useColor ? color("2", " \u270E") : " \u270E");
            }

            rows.add(new String[] {
                    Integer.toString(t.getId()), check, priority, due, name
            });
        }
        printBorderedTable(new String[] {"ID", "Done", "Priority", "Due", "Name"}, rows, useColor);
        if (tasks.stream().anyMatch(Task::hasNotes)) {
            System.out.println(color("2", "\u270E marks a task with notes -- see them with: todo show <id>"));
        }
        return 0;
    }

    /**
     * Prints a box-drawn table (header + rows), column widths sized to
     * content. Drawn with Unicode box-drawing characters rather than
     * plain padded columns so the table has real visual structure even
     * with no ANSI color at all (--no-color, NO_COLOR, or just a plain
     * terminal) -- the same "still looks good without color" standard
     * MarkdownRenderer's notes rendering holds itself to. {@code header}
     * and plain cell text are measured with {@code String.length()};
     * {@code rows}' cells may already carry ANSI styling (color/priority/
     * name), so those are measured with {@link MarkdownRenderer#visibleLength}
     * instead, the same way MarkdownRenderer sizes its own table columns.
     */
    private static void printBorderedTable(String[] header, List<String[]> rows, boolean color) {
        int cols = header.length;
        int[] widths = new int[cols];
        for (int c = 0; c < cols; c++) {
            widths[c] = header[c].length();
        }
        for (String[] row : rows) {
            for (int c = 0; c < cols; c++) {
                widths[c] = Math.max(widths[c], MarkdownRenderer.visibleLength(row[c]));
            }
        }

        String border = color ? "\u001B[2m" : "";
        String reset = color ? "\u001B[0m" : "";
        System.out.println(border + hLine(widths, "┌", "┬", "┐") + reset);

        StringBuilder headerLine = new StringBuilder(border + "│ " + reset);
        for (int c = 0; c < cols; c++) {
            String cell = color ? "\u001B[1m" + header[c] + "\u001B[0m" : header[c];
            headerLine.append(padRight(cell, widths[c], header[c].length()));
            headerLine.append(c < cols - 1 ? border + " │ " + reset : "");
        }
        headerLine.append(border).append(" │").append(reset);
        System.out.println(headerLine);
        System.out.println(border + hLine(widths, "├", "┼", "┤") + reset);

        for (String[] row : rows) {
            StringBuilder line = new StringBuilder(border + "│ " + reset);
            for (int c = 0; c < cols; c++) {
                line.append(padRight(row[c], widths[c], MarkdownRenderer.visibleLength(row[c])));
                line.append(c < cols - 1 ? border + " │ " + reset : "");
            }
            line.append(border).append(" │").append(reset);
            System.out.println(line);
        }
        System.out.println(border + hLine(widths, "└", "┴", "┘") + reset);
    }

    private static String hLine(int[] widths, String left, String mid, String right) {
        StringBuilder sb = new StringBuilder(left);
        for (int c = 0; c < widths.length; c++) {
            sb.append("─".repeat(widths[c] + 2));
            sb.append(c < widths.length - 1 ? mid : right);
        }
        return sb.toString();
    }

    private static String padRight(String text, int width, int visibleLen) {
        int pad = Math.max(width - visibleLen, 0);
        return text + " ".repeat(pad);
    }

    private static int cmdDone(TaskBoard board, String[] args, boolean done) {
        int id = requireId(args, done ? "done" : "undone");
        boolean ok = done ? board.markDone(id) : board.markUndone(id);
        if (!ok) {
            return reportMissingId(id);
        }
        if (jsonOutput) {
            System.out.println(Json.object("event", done ? "done" : "undone", "id", id));
        } else {
            System.out.println(color("32", (done ? "Completed" : "Reopened")) + " task #" + id);
        }
        return 0;
    }

    private static int cmdRemove(TaskBoard board, String[] args) {
        int id = requireId(args, "rm");
        boolean ok = board.removeTask(id);
        if (!ok) {
            return reportMissingId(id);
        }
        if (jsonOutput) {
            System.out.println(Json.object("event", "removed", "id", id));
        } else {
            System.out.println(color("31", "Removed") + " task #" + id);
        }
        return 0;
    }

    private static int cmdEdit(TaskBoard board, String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: todo edit <id> [-n name] [-p priority] [-d due-date] [--no-due]"
                    + " [-m notes] [--no-notes]");
            return 1;
        }
        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + args[0] + "' is not a valid task id.");
        }
        String name = null;
        Priority priority = null;
        LocalDate due = null;
        boolean clearDue = false;
        String notes = null;
        boolean clearNotes = false;

        for (int i = 1; i < args.length; i++) {
            String a = args[i];
            if (isFlag(a, "-n", "--name")) {
                name = requireValue(args, ++i, "--name");
            } else if (isFlag(a, "-p", "--priority")) {
                priority = Priority.fromString(requireValue(args, ++i, "--priority"));
            } else if (isFlag(a, "-d", "--due")) {
                due = parseDate(requireValue(args, ++i, "--due"));
            } else if (isFlag(a, null, "--no-due")) {
                clearDue = true;
            } else if (isFlag(a, "-m", "--notes")) {
                notes = requireValue(args, ++i, "--notes");
            } else if (isFlag(a, null, "--no-notes")) {
                clearNotes = true;
            } else {
                throw new IllegalArgumentException("Unknown option '" + a + "' for edit.");
            }
        }
        boolean ok = board.editTask(id, name, priority, due, clearDue, notes, clearNotes);
        if (!ok) {
            return reportMissingId(id);
        }
        if (jsonOutput) {
            System.out.println(Json.object("event", "updated", "id", id));
        } else {
            System.out.println(color("32", "Updated") + " task #" + id);
        }
        return 0;
    }

    /** `todo show <id>`: full task detail, with any Markdown notes rendered for the terminal. */
    private static int cmdShow(TaskBoard board, String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: todo show <id>");
            return 1;
        }
        int id;
        try {
            id = Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + args[0] + "' is not a valid task id.");
        }
        Optional<Task> found = board.findById(id);
        if (found.isEmpty()) {
            return reportMissingId(id);
        }
        Task t = found.get();

        if (jsonOutput) {
            System.out.println(t.toJson());
            return 0;
        }

        DateTimeFormatter dateFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter createdFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // The ID and the (possibly Markdown-styled) name are each wrapped
        // in their own self-contained ANSI span rather than one span
        // nested inside the other: a style embedded in the name (e.g.
        // "**bold**") carries its own RESET, which would otherwise cut an
        // outer bold short partway through the line.
        boolean useColor = shouldColorize();
        String idPart = color("1", "#" + t.getId());
        String styledName = MarkdownRenderer.styleInline(t.getName(), useColor);
        System.out.println(idPart + "  " + styledName);
        System.out.println("Status:   " + (t.getIsDone() ? color("32", "Done") : color("90", "Pending")));
        System.out.println("Priority: " + colorForPriority(t.getPriority()));
        String due = t.getDueDate() == null ? "-" : t.getDueDate().format(dateFmt);
        if (t.isOverdue()) {
            due = color("31", due + " (overdue)");
        }
        System.out.println("Due:      " + due);
        System.out.println("Created:  " + t.getCreatedAt().format(createdFmt));

        if (t.hasNotes()) {
            System.out.println();
            System.out.println(MarkdownRenderer.render(t.getNotes(), shouldColorize()));
        }
        return 0;
    }

    private static int cmdClear(TaskBoard board, String[] args) {
        boolean doneOnly = args.length > 0 && isFlag(args[0], null, "--done");
        int removed = doneOnly ? board.clearCompleted() : board.clearAll();
        if (jsonOutput) {
            System.out.println(Json.object("event", "cleared", "scope", doneOnly ? "done" : "all", "count", removed));
        } else {
            System.out.println(color("31", "Cleared") + " " + removed + " task(s).");
        }
        return 0;
    }

    /**
     * {@code todo config get/set/unset/list <key> [value]}: thin CLI wrapper
     * around {@link Settings}. Deliberately git-config-like: {@code get} on
     * a missing key exits 1 with no output (so it composes in scripts,
     * e.g. {@code if todo config get auth.google.clientId >/dev/null; then ...}),
     * and {@code list} prints every known key, sorted.
     */
    private static int cmdConfig(String[] args) throws IOException {
        if (args.length == 0) {
            System.err.println("Usage: todo config get <key> | set <key> <value> | unset <key> | list");
            return 1;
        }
        Settings settings = Settings.load();
        String sub = args[0].toLowerCase();
        String[] rest = java.util.Arrays.copyOfRange(args, 1, args.length);

        switch (sub) {
            case "get": {
                if (rest.length == 0) {
                    System.err.println("Usage: todo config get <key>");
                    return 1;
                }
                Optional<String> value = settings.get(rest[0]);
                if (value.isEmpty()) {
                    if (jsonOutput) {
                        System.err.println(Json.object("error", "No such key '" + rest[0] + "'."));
                    }
                    return 1;
                }
                System.out.println(jsonOutput ? Json.object(rest[0], value.get()) : value.get());
                return 0;
            }
            case "set": {
                if (rest.length < 2) {
                    System.err.println("Usage: todo config set <key> <value>");
                    return 1;
                }
                String key = rest[0];
                String value = String.join(" ", java.util.Arrays.copyOfRange(rest, 1, rest.length));
                settings.set(key, value);
                if (jsonOutput) {
                    System.out.println(Json.object("event", "set", "key", key));
                } else {
                    System.out.println(color("32", "Set") + " " + key + ".");
                }
                return 0;
            }
            case "unset": {
                if (rest.length == 0) {
                    System.err.println("Usage: todo config unset <key>");
                    return 1;
                }
                boolean existed = settings.unset(rest[0]);
                if (!existed) {
                    if (jsonOutput) {
                        System.err.println(Json.object("error", "No such key '" + rest[0] + "'."));
                    } else {
                        System.err.println("No such key '" + rest[0] + "'.");
                    }
                    return 1;
                }
                if (jsonOutput) {
                    System.out.println(Json.object("event", "unset", "key", rest[0]));
                } else {
                    System.out.println(color("31", "Unset") + " " + rest[0] + ".");
                }
                return 0;
            }
            case "list": {
                Map<String, String> all = settings.all();
                if (jsonOutput) {
                    for (Map.Entry<String, String> e : all.entrySet()) {
                        System.out.println(Json.object(e.getKey(), e.getValue()));
                    }
                } else {
                    for (Map.Entry<String, String> e : all.entrySet()) {
                        System.out.println(e.getKey() + "=" + e.getValue());
                    }
                }
                return 0;
            }
            default:
                System.err.println("Unknown 'config' subcommand '" + sub + "'. Use get, set, unset, or list.");
                return 1;
        }
    }

    /** {@code todo auth login/logout/status}: see {@link AuthSession} for what each one actually does. */
    private static int cmdAuth(String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: todo auth login <google|github> | logout | status");
            return 1;
        }
        String sub = args[0].toLowerCase();
        try {
            switch (sub) {
                case "login": {
                    if (args.length < 2) {
                        System.err.println("Usage: todo auth login <google|github>");
                        return 1;
                    }
                    OAuthProvider provider = OAuthProvider.fromString(args[1]);
                    AuthSession.login(provider, Settings.load(), System.out);
                    return 0;
                }
                case "logout": {
                    boolean wasLoggedIn = AuthSession.logout();
                    if (jsonOutput) {
                        System.out.println(Json.object("event", "logout", "wasLoggedIn", wasLoggedIn));
                    } else {
                        System.out.println(wasLoggedIn ? "Logged out." : "Not logged in.");
                    }
                    return 0;
                }
                case "status": {
                    System.out.println(AuthSession.statusText());
                    return 0;
                }
                default:
                    System.err.println("Unknown 'auth' subcommand '" + sub + "'. Use login, logout, or status.");
                    return 1;
            }
        } catch (OAuthProvider.AuthException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        } catch (IOException e) {
            System.err.println("Error: " + e.getMessage());
            return 1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.err.println("Login interrupted.");
            return 1;
        }
    }

    /** Reports a not-found task id, in JSON (to stderr) or plain text as appropriate. */
    private static int reportMissingId(int id) {
        if (jsonOutput) {
            System.err.println(Json.object("error", "No task with id " + id, "id", id));
        } else {
            System.err.println("No task with id " + id);
        }
        return 1;
    }

    // ---- helpers ----

    private static String[] stripGlobalFlags(String[] args) {
        List<String> kept = new ArrayList<>();
        for (String a : args) {
            if (a.equals("--no-color")) {
                colorEnabled = false;
            } else if (a.equals("--json")) {
                jsonOutput = true;
            } else {
                kept.add(a);
            }
        }
        return kept.toArray(new String[0]);
    }

    /**
     * Best-effort detection of an interactive terminal. System.console()
     * returns null whenever either stream has been redirected or piped,
     * which is also the standard, dependency-free way to do this in plain
     * Java (no extra library needed to ask the OS directly).
     */
    private static boolean isTty() {
        return System.console() != null;
    }

    private static boolean isFlag(String arg, String shortForm, String longForm) {
        return (shortForm != null && arg.equals(shortForm)) || (longForm != null && arg.equals(longForm));
    }

    private static String requireValue(String[] args, int index, String flagName) {
        if (index >= args.length) {
            throw new IllegalArgumentException(flagName + " requires a value.");
        }
        return args[index];
    }

    private static int requireId(String[] args, String commandName) {
        if (args.length == 0) {
            throw new IllegalArgumentException("Usage: todo " + commandName + " <id>");
        }
        try {
            return Integer.parseInt(args[0]);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + args[0] + "' is not a valid task id.");
        }
    }

    private static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid date '" + text + "'. Use yyyy-MM-dd.");
        }
    }

    private static String color(String ansiCode, String text) {
        if (!shouldColorize()) {
            return text;
        }
        return "\u001B[" + ansiCode + "m" + text + "\u001B[0m";
    }

    /**
     * Whether to emit ANSI codes anywhere in this app's output.
     * FORCE_COLOR/NO_COLOR (https://no-color.org) take precedence over
     * everything else, same precedence git/ripgrep use; otherwise it
     * comes down to the existing --no-color flag and whether stdout is a
     * real terminal. One policy for all colored output (the add/done/rm/
     * list/show messages alike) rather than two slightly different ones.
     */
    private static boolean shouldColorize() {
        Boolean fromEnv = MarkdownRenderer.colorFromEnvironment();
        if (fromEnv != null) {
            return fromEnv;
        }
        return colorEnabled && isTty();
    }

    private static String colorForPriority(Priority p) {
        switch (p) {
            case HIGH: return color("31", p.display());
            case MEDIUM: return color("33", p.display());
            case LOW: return color("36", p.display());
            default: return p.display();
        }
    }

    private static void printHelp() {
        System.out.println(
                "CLI To-Do List - manage your tasks from the terminal\n\n" +
                "Usage:\n" +
                "  todo add \"<name>\" [-p|--priority high|medium|low] [-d|--due yyyy-MM-dd]\n" +
                "                     [-m|--notes \"<markdown>\"]\n" +
                "  todo list [-a|--all | -p|--pending | -c|--completed] [--sort priority|due|created]\n" +
                "  todo show <id>\n" +
                "  todo done <id>\n" +
                "  todo undone <id>\n" +
                "  todo rm <id>\n" +
                "  todo edit <id> [-n|--name \"<name>\"] [-p|--priority <p>] [-d|--due <date>] [--no-due]\n" +
                "                 [-m|--notes \"<markdown>\"] [--no-notes]\n" +
                "  todo clear [--done]\n" +
                "  todo config get <key> | set <key> <value> | unset <key> | list\n" +
                "  todo auth login <google|github> | logout | status\n" +
                "  todo privacy\n" +
                "  todo terms\n" +
                "  todo gui\n" +
                "  todo help\n" +
                "  todo version\n\n" +
                "Global flags:\n" +
                "  --no-color   disable colored output\n" +
                "  --json       emit JSON (one object per line) instead of text\n\n" +
                "Examples:\n" +
                "  todo add \"Finish final year project\" -p high -d 2026-12-05\n" +
                "  echo \"Buy milk\" | todo add -p medium        # read name from stdin\n" +
                "  todo add \"Plan trip\" -m \"# Itinerary\\n- Flights\\n- Hotel\"\n" +
                "  todo show 3                                # view a task, with notes rendered\n" +
                "  todo list --pending --sort due\n" +
                "  todo list --json | jq .                    # scripting/other tools\n" +
                "  todo done 2\n" +
                "  todo edit 2 -p low --no-due -m \"**call back** Tuesday\"\n" +
                "  todo clear --done\n" +
                "  todo config set auth.github.clientId <id>  # one-time setup, see docs/oauth-setup.md\n" +
                "  todo auth login github                     # or: todo auth login google\n" +
                "  todo auth status\n" +
                "  todo gui                                   # open the desktop (Swing) GUI\n\n" +
                "When stdout isn't a terminal (piped/redirected), `list` automatically\n" +
                "switches to plain, tab-separated, line-delimited output instead of the\n" +
                "colored table, so it composes cleanly with other tools.\n\n" +
                "A task's notes (-m|--notes) are free-form Markdown, shown by `todo show`\n" +
                "through a small built-in renderer: headings, bold/italic, inline code,\n" +
                "links, blockquotes, bullet/numbered lists, and horizontal rules all look\n" +
                "right whether or not color is active (real terminal, --no-color not set,\n" +
                "NO_COLOR unset) -- without color the markup is cleanly stripped rather\n" +
                "than left as literal '#'/'**' characters. FORCE_COLOR and NO_COLOR\n" +
                "(https://no-color.org) are honored for notes rendering specifically.\n\n" +
                "Tasks are saved automatically (atomically) to " + AuthSession.currentTaskFile() + "\n" +
                "(set TODO_CLI_HOME to store them somewhere else instead).\n\n" +
                "`todo auth login` signs you in with Google or GitHub so a shared machine\n" +
                "can tell users' task files apart -- it's local identity only, not cloud\n" +
                "sync. See `todo privacy` / `todo terms` for exactly what that does and\n" +
                "doesn't mean, and docs/oauth-setup.md for one-time setup.");
    }
}

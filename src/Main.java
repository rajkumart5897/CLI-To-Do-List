import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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
 *   todo clear [--done]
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
 */
public class Main {
    private static boolean colorEnabled = true;
    private static boolean jsonOutput = false;

    public static void main(String[] args) {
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

        TaskStorage storage = new TaskStorage(TaskStorage.defaultLocation());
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
<<<<<<< HEAD
                    System.out.println("todo (CLI-To-Do-List) version 2.1.0");
=======
                    System.out.println("todo (CLI-To-Do-List) version 2.2.0");
>>>>>>> bd3b0e2 (Adding material gui)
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

        for (int i = 0; i < args.length; i++) {
            String a = args[i];
            if (isFlag(a, "-p", "--priority")) {
                priority = Priority.fromString(requireValue(args, ++i, "--priority"));
            } else if (isFlag(a, "-d", "--due")) {
                due = parseDate(requireValue(args, ++i, "--due"));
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
            System.err.println("Usage: todo add \"<task name>\" [-p priority] [-d due-date]");
            System.err.println("       or pipe one task name per line via stdin, e.g. echo \"Buy milk\" | todo add");
            return 1;
        }

        for (String n : names) {
            Task task = board.addTask(n, priority, due);
            if (jsonOutput) {
                System.out.println(task.toJson());
            } else {
                System.out.println(color("32", "Added") + " task #" + task.getId() + ": " + task.getName());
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

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        System.out.printf("%-4s %-4s %-8s %-12s %s%n", "ID", "Done", "Priority", "Due", "Name");
        for (Task t : tasks) {
            String check = t.getIsDone() ? color("32", "[x]") : color("90", "[ ]");
            String due = t.getDueDate() == null ? "-" : t.getDueDate().format(fmt);
            if (t.isOverdue()) {
                due = color("31", due + " (overdue)");
            }
            String priority = colorForPriority(t.getPriority());
            String name = t.getIsDone() ? color("90", t.getName()) : t.getName();
            System.out.printf("%-4d %-4s %-8s %-12s %s%n", t.getId(), check, priority, due, name);
        }
        return 0;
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
            System.err.println("Usage: todo edit <id> [-n name] [-p priority] [-d due-date] [--no-due]");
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
            } else {
                throw new IllegalArgumentException("Unknown option '" + a + "' for edit.");
            }
        }
        boolean ok = board.editTask(id, name, priority, due, clearDue);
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
        if (!colorEnabled || !isTty()) {
            return text;
        }
        return "\u001B[" + ansiCode + "m" + text + "\u001B[0m";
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
                "  todo list [-a|--all | -p|--pending | -c|--completed] [--sort priority|due|created]\n" +
                "  todo done <id>\n" +
                "  todo undone <id>\n" +
                "  todo rm <id>\n" +
                "  todo edit <id> [-n|--name \"<name>\"] [-p|--priority <p>] [-d|--due <date>] [--no-due]\n" +
                "  todo clear [--done]\n" +
                "  todo gui\n" +
                "  todo help\n" +
                "  todo version\n\n" +
                "Global flags:\n" +
                "  --no-color   disable colored output\n" +
                "  --json       emit JSON (one object per line) instead of text\n\n" +
                "Examples:\n" +
                "  todo add \"Finish final year project\" -p high -d 2026-12-05\n" +
                "  echo \"Buy milk\" | todo add -p medium        # read name from stdin\n" +
                "  todo list --pending --sort due\n" +
                "  todo list --json | jq .                    # scripting/other tools\n" +
                "  todo done 2\n" +
                "  todo edit 2 -p low --no-due\n" +
                "  todo clear --done\n" +
                "  todo gui                                   # open the desktop (Swing) GUI\n\n" +
                "When stdout isn't a terminal (piped/redirected), `list` automatically\n" +
                "switches to plain, tab-separated, line-delimited output instead of the\n" +
                "colored table, so it composes cleanly with other tools.\n\n" +
                "Tasks are saved automatically (atomically) to " + TaskStorage.defaultLocation());
    }
}

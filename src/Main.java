import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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
 *   todo help
 *
 * Global flag: --no-color disables ANSI colored output.
 */
public class Main {
    private static boolean colorEnabled = true;

    public static void main(String[] args) {
        args = stripGlobalFlags(args);

        if (args.length == 0) {
            printHelp();
            return;
        }

        String command = args[0].toLowerCase();
        String[] rest = java.util.Arrays.copyOfRange(args, 1, args.length);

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
                    System.out.println("todo (CLI-To-Do-List) version 2.0.0");
                    break;
                default:
                    System.err.println("Unknown command: '" + command + "'");
                    printHelp();
                    exitCode = 1;
            }
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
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

    private static int cmdAdd(TaskBoard board, String[] args) {
        if (args.length == 0) {
            System.err.println("Usage: todo add \"<task name>\" [-p priority] [-d due-date]");
            return 1;
        }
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
        if (name == null || name.isBlank()) {
            System.err.println("Error: task name is required.");
            return 1;
        }
        Task task = board.addTask(name, priority, due);
        System.out.println(color("32", "Added") + " task #" + task.getId() + ": " + task.getName());
        return 0;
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
            System.err.println("No task with id " + id);
            return 1;
        }
        System.out.println(color("32", (done ? "Completed" : "Reopened")) + " task #" + id);
        return 0;
    }

    private static int cmdRemove(TaskBoard board, String[] args) {
        int id = requireId(args, "rm");
        boolean ok = board.removeTask(id);
        if (!ok) {
            System.err.println("No task with id " + id);
            return 1;
        }
        System.out.println(color("31", "Removed") + " task #" + id);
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
            System.err.println("No task with id " + id);
            return 1;
        }
        System.out.println(color("32", "Updated") + " task #" + id);
        return 0;
    }

    private static int cmdClear(TaskBoard board, String[] args) {
        boolean doneOnly = args.length > 0 && isFlag(args[0], null, "--done");
        int removed = doneOnly ? board.clearCompleted() : board.clearAll();
        System.out.println(color("31", "Cleared") + " " + removed + " task(s).");
        return 0;
    }

    // ---- helpers ----

    private static String[] stripGlobalFlags(String[] args) {
        java.util.List<String> kept = new java.util.ArrayList<>();
        for (String a : args) {
            if (a.equals("--no-color")) {
                colorEnabled = false;
            } else {
                kept.add(a);
            }
        }
        return kept.toArray(new String[0]);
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
        if (!colorEnabled) {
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
                "  todo help\n" +
                "  todo version\n\n" +
                "Global flags:\n" +
                "  --no-color   disable colored output\n\n" +
                "Examples:\n" +
                "  todo add \"Finish final year project\" -p high -d 2026-12-05\n" +
                "  todo list --pending --sort due\n" +
                "  todo done 2\n" +
                "  todo edit 2 -p low --no-due\n" +
                "  todo clear --done\n\n" +
                "Tasks are saved automatically to " + TaskStorage.defaultLocation());
    }
}

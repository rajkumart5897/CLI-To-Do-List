import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes the task list to a simple CSV file on disk.
 *
 * File format (one task per line):
 *   id,done,priority,dueDate,createdAt,"name","notes"
 *
 * "name" and "notes" are CSV-quoted so they may safely contain commas;
 * quotes inside either are escaped by doubling them, per standard CSV
 * convention. "notes" is free-form Markdown and may itself contain line
 * breaks, which would otherwise split one task across multiple physical
 * lines; to keep the documented "one task per line" format exactly true,
 * any real newline in notes is escaped to a literal backslash-n (and any
 * literal backslash to a doubled backslash) before writing, and reversed
 * on read -- see {@link #escapeNotes} / {@link #unescapeNotes}.
 *
 * Lines written by a version of this app before notes existed have only
 * six fields; they still load fine, with notes left null.
 */
public class TaskStorage {
    private final Path file;

    public TaskStorage(Path file) {
        this.file = file;
    }

    /**
     * Default location: ~/.todo-cli/tasks.csv.
     *
     * A {@code TODO_CLI_HOME} environment variable overrides the directory
     * (the file is always named {@code tasks.csv} within it). This exists
     * mainly for native installers / admin-managed machines that want tasks
     * stored somewhere other than the invoking user's home directory (a
     * shared drive, a per-app data folder, etc.) without patching the app;
     * most people never need to set it.
     */
    public static Path defaultLocation() {
        String override = System.getenv("TODO_CLI_HOME");
        if (override != null && !override.isBlank()) {
            return Path.of(override, "tasks.csv");
        }
        String home = System.getProperty("user.home", ".");
        return Path.of(home, ".todo-cli", "tasks.csv");
    }

    public List<Task> load() throws IOException {
        List<Task> tasks = new ArrayList<>();
        if (!Files.exists(file)) {
            return tasks;
        }
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            Task task = parseLine(line);
            if (task != null) {
                tasks.add(task);
            }
        }
        return tasks;
    }

    /**
     * Writes the task list atomically: the new content is written to a
     * sibling temp file first, then swapped into place with a single
     * filesystem rename. A reader (or a concurrently running `todo`
     * command) can therefore never observe a partially-written file,
     * even if this process is killed mid-save.
     */
    public void save(List<Task> tasks) throws IOException {
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        StringBuilder sb = new StringBuilder();
        for (Task t : tasks) {
            sb.append(toLine(t)).append(System.lineSeparator());
        }

        Path tmp = createTempSibling(parent);
        try {
            Files.writeString(tmp, sb.toString(), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (java.nio.file.AtomicMoveNotSupportedException e) {
                // Some filesystems (e.g. certain network mounts) can't do an
                // atomic rename; fall back to a plain (non-atomic) replace
                // rather than failing the whole save.
                Files.move(tmp, file, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(tmp); // no-op once the move above has succeeded
        }
    }

    private Path createTempSibling(Path parent) throws IOException {
        Path dir = parent == null ? Path.of(".") : parent;
        String prefix = fileNameOrDefault() + ".";
        return Files.createTempFile(dir, prefix, ".tmp");
    }

    private String fileNameOrDefault() {
        Path name = file.getFileName();
        return name == null ? "tasks" : name.toString();
    }

    public Path getFile() {
        return file;
    }

    // ---- line encoding/decoding ----

    private static String toLine(Task t) {
        String due = t.getDueDate() == null ? "" : t.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE);
        String created = t.getCreatedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
        return String.join(",",
                Integer.toString(t.getId()),
                Boolean.toString(t.getIsDone()),
                t.getPriority().name(),
                due,
                created,
                quote(t.getName()),
                quote(escapeNotes(t.getNotes())));
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }

    /** Backslash-escapes real newlines (and backslashes) so notes survive as a single physical line. */
    private static String escapeNotes(String notes) {
        if (notes == null) {
            return "";
        }
        return notes.replace("\\", "\\\\").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static String unescapeNotes(String escaped) {
        if (escaped.isEmpty()) {
            return null;
        }
        StringBuilder sb = new StringBuilder(escaped.length());
        for (int i = 0; i < escaped.length(); i++) {
            char c = escaped.charAt(i);
            if (c == '\\' && i + 1 < escaped.length()) {
                char next = escaped.charAt(i + 1);
                if (next == 'n') {
                    sb.append('\n');
                    i++;
                    continue;
                } else if (next == 'r') {
                    sb.append('\r');
                    i++;
                    continue;
                } else if (next == '\\') {
                    sb.append('\\');
                    i++;
                    continue;
                }
            }
            sb.append(c);
        }
        return sb.toString();
    }

    private static Task parseLine(String line) {
        List<String> fields = splitCsv(line);
        if (fields.size() < 6) {
            return null; // malformed/corrupt line, skip rather than crash
        }
        try {
            int id = Integer.parseInt(fields.get(0));
            boolean done = Boolean.parseBoolean(fields.get(1));
            Priority priority = Priority.valueOf(fields.get(2));
            String dueStr = fields.get(3);
            LocalDate due = dueStr.isBlank() ? null : LocalDate.parse(dueStr, DateTimeFormatter.ISO_LOCAL_DATE);
            LocalDateTime created = LocalDateTime.parse(fields.get(4), DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            String name = fields.get(5);
            String notes = fields.size() >= 7 ? unescapeNotes(fields.get(6)) : null;
            return new Task(id, name, done, priority, due, created, notes);
        } catch (Exception e) {
            return null; // skip unreadable lines instead of failing the whole load
        }
    }

    /**
     * General quoted-CSV row splitter: fields are comma-separated outside
     * quotes; a field wrapped in double quotes may contain commas, and an
     * embedded quote is written doubled ({@code ""}), per standard CSV
     * convention. Unquoted fields (the plain id/done/priority/due/created
     * columns) parse the same way, so this replaces the old splitter that
     * only understood quoting on a single trailing column.
     */
    private static List<String> splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        int i = 0;
        int n = line.length();
        while (i <= n) {
            StringBuilder field = new StringBuilder();
            if (i < n && line.charAt(i) == '"') {
                i++; // opening quote
                while (i < n) {
                    char c = line.charAt(i);
                    if (c == '"') {
                        if (i + 1 < n && line.charAt(i + 1) == '"') {
                            field.append('"');
                            i += 2;
                        } else {
                            i++; // closing quote
                            break;
                        }
                    } else {
                        field.append(c);
                        i++;
                    }
                }
            } else {
                while (i < n && line.charAt(i) != ',') {
                    field.append(line.charAt(i));
                    i++;
                }
            }
            fields.add(field.toString());
            if (i >= n || line.charAt(i) != ',') {
                break;
            }
            i++; // skip the comma
        }
        return fields;
    }
}

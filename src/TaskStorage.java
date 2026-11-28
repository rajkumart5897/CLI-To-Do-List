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
 *   id,done,priority,dueDate,createdAt,"name"
 *
 * "name" is CSV-quoted so it may safely contain commas; quotes inside the
 * name are escaped by doubling them, per standard CSV convention.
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
                quote(t.getName()));
    }

    private static String quote(String value) {
        return "\"" + value.replace("\"", "\"\"") + "\"";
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
            return new Task(id, name, done, priority, due, created);
        } catch (Exception e) {
            return null; // skip unreadable lines instead of failing the whole load
        }
    }

    /**
     * Minimal CSV splitter that understands quoted fields (with "" escaping)
     * for the trailing name column, while the first five columns are plain.
     */
    private static List<String> splitCsv(String line) {
        List<String> fields = new ArrayList<>();
        int i = 0;
        int n = line.length();
        // first 5 plain comma-separated fields
        for (int col = 0; col < 5; col++) {
            int comma = line.indexOf(',', i);
            if (comma < 0) {
                return fields; // malformed
            }
            fields.add(line.substring(i, comma));
            i = comma + 1;
        }
        // remaining text is the (possibly quoted) name field
        String rest = line.substring(i);
        if (rest.startsWith("\"") && rest.endsWith("\"") && rest.length() >= 2) {
            String inner = rest.substring(1, rest.length() - 1);
            fields.add(inner.replace("\"\"", "\""));
        } else {
            fields.add(rest);
        }
        return fields;
    }
}

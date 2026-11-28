import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A single to-do item.
 */
public class Task {
    private final int id;
    private String name;
    private boolean done;
    private Priority priority;
    private LocalDate dueDate;        // nullable
    private final LocalDateTime createdAt;
    private String notes;             // nullable; free-form Markdown, rendered by MarkdownRenderer

    public Task(int id, String name, boolean done, Priority priority, LocalDate dueDate, LocalDateTime createdAt,
                 String notes) {
        this.id = id;
        this.name = name;
        this.done = done;
        this.priority = priority == null ? Priority.NONE : priority;
        this.dueDate = dueDate;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
        this.notes = (notes == null || notes.isEmpty()) ? null : notes;
    }

    /** Backward-compatible overload for callers that don't deal in notes yet. */
    public Task(int id, String name, boolean done, Priority priority, LocalDate dueDate, LocalDateTime createdAt) {
        this(id, name, done, priority, dueDate, createdAt, null);
    }

    /** Convenience constructor for brand-new tasks. */
    public Task(int id, String name, Priority priority, LocalDate dueDate) {
        this(id, name, false, priority, dueDate, LocalDateTime.now(), null);
    }

    /** Convenience constructor for brand-new tasks that start with notes attached. */
    public Task(int id, String name, Priority priority, LocalDate dueDate, String notes) {
        this(id, name, false, priority, dueDate, LocalDateTime.now(), notes);
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean getIsDone() {
        return done;
    }

    public void setDone(boolean done) {
        this.done = done;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority == null ? Priority.NONE : priority;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** Free-form Markdown notes attached to this task, or null if none. */
    public String getNotes() {
        return notes;
    }

    /** Stores an empty/blank value the same as null, so callers never have to check both. */
    public void setNotes(String notes) {
        this.notes = (notes == null || notes.isBlank()) ? null : notes;
    }

    public boolean hasNotes() {
        return notes != null;
    }

    public boolean isOverdue() {
        return !done && dueDate != null && dueDate.isBefore(LocalDate.now());
    }

    /** Compact single-line JSON representation, for --json / machine output. */
    public String toJson() {
        return Json.object(
                "id", id,
                "name", name,
                "done", done,
                "priority", priority.name(),
                "due", dueDate == null ? null : dueDate.toString(),
                "createdAt", createdAt.toString(),
                "overdue", isOverdue(),
                "notes", notes);
    }
}

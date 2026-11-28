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

    public Task(int id, String name, boolean done, Priority priority, LocalDate dueDate, LocalDateTime createdAt) {
        this.id = id;
        this.name = name;
        this.done = done;
        this.priority = priority == null ? Priority.NONE : priority;
        this.dueDate = dueDate;
        this.createdAt = createdAt == null ? LocalDateTime.now() : createdAt;
    }

    /** Convenience constructor for brand-new tasks. */
    public Task(int id, String name, Priority priority, LocalDate dueDate) {
        this(id, name, false, priority, dueDate, LocalDateTime.now());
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
                "overdue", isOverdue());
    }
}

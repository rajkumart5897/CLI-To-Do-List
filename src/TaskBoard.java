import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * In-memory task list backed by a TaskStorage for persistence.
 */
public class TaskBoard {
    public enum Filter { ALL, PENDING, DONE }
    public enum Sort { NONE, PRIORITY, DUE, CREATED }

    private final List<Task> tasks = new ArrayList<>();
    private final TaskStorage storage;
    private int nextId = 1;

    public TaskBoard(TaskStorage storage) {
        this.storage = storage;
    }

    /** Loads tasks from disk. Safe to call once at startup. */
    public void load() throws IOException {
        tasks.clear();
        tasks.addAll(storage.load());
        nextId = tasks.stream().mapToInt(Task::getId).max().orElse(0) + 1;
    }

    public void save() throws IOException {
        storage.save(tasks);
    }

    public Task addTask(String name, Priority priority, java.time.LocalDate dueDate) {
        return addTask(name, priority, dueDate, null);
    }

    public Task addTask(String name, Priority priority, java.time.LocalDate dueDate, String notes) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Task name cannot be empty.");
        }
        Task task = new Task(nextId++, name.trim(), priority, dueDate, notes);
        tasks.add(task);
        return task;
    }

    /** Backward-compatible overload matching the original simple API. */
    public void addTask(Task task) {
        tasks.add(task);
        if (task.getId() >= nextId) {
            nextId = task.getId() + 1;
        }
    }

    public Optional<Task> findById(int id) {
        return tasks.stream().filter(t -> t.getId() == id).findFirst();
    }

    public boolean markDone(int id) {
        return findById(id).map(t -> { t.setDone(true); return true; }).orElse(false);
    }

    public boolean markUndone(int id) {
        return findById(id).map(t -> { t.setDone(false); return true; }).orElse(false);
    }

    public boolean removeTask(int id) {
        return tasks.removeIf(t -> t.getId() == id);
    }

    public boolean editTask(int id, String newName, Priority newPriority, java.time.LocalDate newDueDate,
                             boolean clearDueDate) {
        return editTask(id, newName, newPriority, newDueDate, clearDueDate, null, false);
    }

    public boolean editTask(int id, String newName, Priority newPriority, java.time.LocalDate newDueDate,
                             boolean clearDueDate, String newNotes, boolean clearNotes) {
        Optional<Task> found = findById(id);
        if (found.isEmpty()) {
            return false;
        }
        Task task = found.get();
        if (newName != null && !newName.isBlank()) {
            task.setName(newName.trim());
        }
        if (newPriority != null) {
            task.setPriority(newPriority);
        }
        if (clearDueDate) {
            task.setDueDate(null);
        } else if (newDueDate != null) {
            task.setDueDate(newDueDate);
        }
        if (clearNotes) {
            task.setNotes(null);
        } else if (newNotes != null) {
            task.setNotes(newNotes);
        }
        return true;
    }

    /** Removes all completed tasks, returning how many were removed. */
    public int clearCompleted() {
        int before = tasks.size();
        tasks.removeIf(Task::getIsDone);
        return before - tasks.size();
    }

    /** Removes every task, returning how many were removed. */
    public int clearAll() {
        int count = tasks.size();
        tasks.clear();
        return count;
    }

    public int size() {
        return tasks.size();
    }

    public List<Task> getTasks(Filter filter, Sort sort) {
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            switch (filter) {
                case PENDING:
                    if (!t.getIsDone()) result.add(t);
                    break;
                case DONE:
                    if (t.getIsDone()) result.add(t);
                    break;
                case ALL:
                default:
                    result.add(t);
            }
        }
        Comparator<Task> cmp;
        switch (sort) {
            case PRIORITY:
                cmp = Comparator.comparing(Task::getPriority);
                break;
            case DUE:
                cmp = Comparator.comparing(
                        (Task t) -> t.getDueDate() == null,
                        Comparator.naturalOrder()) // tasks without a due date sort last
                        .thenComparing(t -> t.getDueDate() == null
                                ? java.time.LocalDate.MAX : t.getDueDate());
                break;
            case CREATED:
                cmp = Comparator.comparing(Task::getCreatedAt);
                break;
            case NONE:
            default:
                cmp = Comparator.comparingInt(Task::getId);
        }
        result.sort(cmp);
        return result;
    }

    /** Kept for backward compatibility with the original simple CLI output. */
    public void displayTasks() {
        for (Task task : tasks) {
            System.out.println("Task Name: " + task.getName() + ", Is Done: " + task.getIsDone());
        }
    }
}

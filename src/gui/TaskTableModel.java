import javax.swing.table.AbstractTableModel;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Table model that reads straight from a shared {@link TaskBoard}; the
 * board stays the single source of truth, and {@link #reload()} re-reads
 * it (applying the current filter) after every mutation.
 */
public final class TaskTableModel extends AbstractTableModel {
    private static final String[] COLS = {"", "ID", "Name", "Priority", "Due"};

    private TaskBoard board;
    private List<Task> rows = List.of();
    private TaskBoard.Filter filter = TaskBoard.Filter.ALL;

    public TaskTableModel(TaskBoard board) {
        this.board = board;
    }

    /**
     * Points this model at a different board -- e.g. the GUI's account
     * switching between the anonymous task file and a signed-in
     * identity's own one. Call {@link #reload()} right after to repaint
     * the table from it.
     */
    public void retarget(TaskBoard newBoard) {
        this.board = newBoard;
    }

    public void setFilter(TaskBoard.Filter f) {
        this.filter = f;
    }

    public void reload() {
        rows = board.getTasks(filter, TaskBoard.Sort.NONE);
        fireTableDataChanged();
    }

    public Task taskAt(int modelRow) {
        return rows.get(modelRow);
    }

    @Override public int getRowCount() { return rows.size(); }
    @Override public int getColumnCount() { return COLS.length; }
    @Override public String getColumnName(int c) { return COLS[c]; }

    @Override
    public Class<?> getColumnClass(int columnIndex) {
        return columnIndex == 0 ? Boolean.class : String.class;
    }

    @Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
        return columnIndex == 0;
    }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Task t = rows.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> t.getIsDone();
            case 1 -> Integer.toString(t.getId());
            case 2 -> t.getName();
            case 3 -> t.getPriority().display();
            case 4 -> t.getDueDate() == null ? "—"
                    : t.getDueDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
                    + (t.isOverdue() ? " (overdue)" : "");
            default -> "";
        };
    }

    @Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
        if (columnIndex == 0) {
            // The actual done/undone mutation happens in a TableModelListener
            // registered by MainWindow (it needs the task's old state too);
            // this just lets the edit commit and fires the change.
            fireTableCellUpdated(rowIndex, columnIndex);
        }
    }
}

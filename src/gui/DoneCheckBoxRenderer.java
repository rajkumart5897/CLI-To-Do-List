import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;
import java.awt.Component;

/**
 * Renders the leading "done" column as a {@link MaterialCheckBox} that
 * matches the row's background (overdue tint / selection), so it reads as
 * part of the row rather than a separate control.
 */
public final class DoneCheckBoxRenderer implements TableCellRenderer {
    private final TaskRowRenderer rowColors;
    private final MaterialCheckBox box = MaterialCheckBox.forTableCell();

    public DoneCheckBoxRenderer(TaskRowRenderer rowColors) {
        this.rowColors = rowColors;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        box.setSelected(Boolean.TRUE.equals(value));
        box.setBackground(rowColors.rowBackground(table, row, isSelected));
        return box;
    }
}

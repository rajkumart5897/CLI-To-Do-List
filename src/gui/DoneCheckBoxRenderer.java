import javax.swing.JCheckBox;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;
import java.awt.Component;

/**
 * Renders the leading "done" column as a plain checkbox that matches the
 * row's background (overdue tint / stripe / selection), so it reads as
 * part of the row rather than a separate control.
 */
public final class DoneCheckBoxRenderer implements TableCellRenderer {
    private final TaskRowRenderer rowColors;

    public DoneCheckBoxRenderer(TaskRowRenderer rowColors) {
        this.rowColors = rowColors;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        JCheckBox box = new JCheckBox();
        box.setHorizontalAlignment(SwingConstants.CENTER);
        box.setSelected(Boolean.TRUE.equals(value));
        box.setOpaque(true);
        box.setBackground(rowColors.rowBackground(table, row, isSelected));
        return box;
    }
}

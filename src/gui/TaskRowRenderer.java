import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Renders task rows with Material-ish semantic color: priority text in
 * its role color, overdue rows tinted with the Material error-container
 * color, alternating row stripes on surface, and a strikethrough on
 * completed task names.
 */
public final class TaskRowRenderer extends DefaultTableCellRenderer {
    private final TaskTableModel model;

    public TaskRowRenderer(TaskTableModel model) {
        this.model = model;
    }

    /** Exposed so other renderers (e.g. the done checkbox) can match row background. */
    public Color rowBackground(JTable table, int viewRow, boolean isSelected) {
        if (isSelected) return MaterialTheme.SELECTION_TINT;
        Task t = model.taskAt(table.convertRowIndexToModel(viewRow));
        if (t.isOverdue()) return MaterialTheme.OVERDUE_TINT;
        return (viewRow % 2 == 0) ? MaterialTheme.SURFACE : MaterialTheme.ROW_STRIPE;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        int modelRow = table.convertRowIndexToModel(row);
        Task t = model.taskAt(modelRow);
        label.setBorder(new EmptyBorder(0, 10, 0, 10));
        label.setBackground(rowBackground(table, row, isSelected));
        label.setOpaque(true);

        int modelCol = table.convertColumnIndexToModel(column);
        switch (modelCol) {
            case 2 -> { // name
                String text = String.valueOf(value);
                label.setText(t.getIsDone() ? "<html><strike>" + escape(text) + "</strike></html>" : text);
                label.setForeground(t.getIsDone() ? MaterialTheme.ON_SURFACE_DISABLED : MaterialTheme.ON_SURFACE_HIGH);
            }
            case 3 -> { // priority
                label.setForeground(switch (t.getPriority()) {
                    case HIGH -> MaterialTheme.HIGH;
                    case MEDIUM -> MaterialTheme.MEDIUM;
                    case LOW -> MaterialTheme.LOW;
                    case NONE -> MaterialTheme.ON_SURFACE_MED;
                });
                label.setFont(label.getFont().deriveFont(Font.BOLD));
            }
            case 4 -> label.setForeground(t.isOverdue() ? MaterialTheme.ERROR : MaterialTheme.ON_SURFACE_HIGH); // due
            default -> label.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        }
        return label;
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}

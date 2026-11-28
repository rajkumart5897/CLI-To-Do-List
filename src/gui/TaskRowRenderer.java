import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * Renders task rows with semantic color: a small priority dot next to
 * the priority label, overdue rows tinted with the error-container
 * color, a hairline divider between rows, and a strikethrough on
 * completed task names. All colors come from {@link MaterialTheme} each
 * time a cell is rendered, so theme switches need no extra handling.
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
        return t.isOverdue() ? MaterialTheme.OVERDUE_TINT : MaterialTheme.SURFACE;
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                     boolean hasFocus, int row, int column) {
        JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, false, row, column);
        int modelRow = table.convertRowIndexToModel(row);
        Task t = model.taskAt(modelRow);
        label.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, MaterialTheme.DIVIDER),
                BorderFactory.createEmptyBorder(0, 10, 0, 10)));
        label.setBackground(rowBackground(table, row, isSelected));
        label.setOpaque(true);
        label.setIcon(null);

        int modelCol = table.convertColumnIndexToModel(column);
        switch (modelCol) {
            case 2 -> { // name
                String text = String.valueOf(value);
                label.setText(t.getIsDone() ? "<html><strike>" + escape(text) + "</strike></html>" : text);
                label.setForeground(t.getIsDone() ? MaterialTheme.ON_SURFACE_DISABLED : MaterialTheme.ON_SURFACE_HIGH);
            }
            case 3 -> { // priority: colored dot + plain label
                Color dot = switch (t.getPriority()) {
                    case HIGH -> MaterialTheme.HIGH;
                    case MEDIUM -> MaterialTheme.MEDIUM;
                    case LOW -> MaterialTheme.LOW;
                    case NONE -> MaterialTheme.ON_SURFACE_DISABLED;
                };
                label.setIcon(new Dot(t.getIsDone() ? MaterialTheme.ON_SURFACE_DISABLED : dot));
                label.setIconTextGap(8);
                label.setForeground(t.getIsDone() ? MaterialTheme.ON_SURFACE_DISABLED
                        : t.getPriority() == Priority.NONE ? MaterialTheme.ON_SURFACE_MED
                        : MaterialTheme.ON_SURFACE_HIGH);
            }
            case 4 -> label.setForeground(t.isOverdue() && !t.getIsDone() ? MaterialTheme.ERROR
                    : t.getIsDone() ? MaterialTheme.ON_SURFACE_DISABLED
                    : MaterialTheme.ON_SURFACE_MED); // due
            case 1 -> label.setForeground(MaterialTheme.ON_SURFACE_MED); // id
            default -> label.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        }
        return label;
    }

    private String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    /** An 9px filled circle used as the priority marker. */
    private record Dot(Color color) implements Icon {
        @Override public int getIconWidth() { return 9; }
        @Override public int getIconHeight() { return 9; }
        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, 9, 9);
            g2.dispose();
        }
    }
}

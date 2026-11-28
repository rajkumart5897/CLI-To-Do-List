import javax.swing.DefaultListCellRenderer;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

/** Modal Add/Edit task dialog, styled with Material text fields and text buttons. */
public final class TaskDialog extends JDialog {

    /** The validated result of a successful Save; empty if the dialog was cancelled. */
    public record Result(String name, Priority priority, LocalDate due, boolean clearDue) {}

    private Result result;
    private final JTextField nameField = new JTextField(24);
    private final JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
    private final JTextField dueField = new JTextField(10);
    private final JCheckBox clearDueBox = new JCheckBox("No due date");

    public TaskDialog(JFrame owner, String title, Task existing) {
        super(owner, title, true);
        setResizable(false);
        getContentPane().setBackground(MaterialTheme.SURFACE);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(MaterialTheme.SURFACE);
        form.setBorder(new EmptyBorder(22, 24, 12, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(7, 6, 7, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        priorityCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                            boolean isSelected, boolean cellHasFocus) {
                return super.getListCellRendererComponent(list, ((Priority) value).display(), index, isSelected, cellHasFocus);
            }
        });

        addRow(form, gc, 0, "Task name", nameField);
        addRow(form, gc, 1, "Priority", priorityCombo);
        addRow(form, gc, 2, "Due (yyyy-MM-dd)", dueField);

        gc.gridx = 1;
        gc.gridy = 3;
        form.add(clearDueBox, gc);

        if (existing != null) {
            nameField.setText(existing.getName());
            priorityCombo.setSelectedItem(existing.getPriority());
            if (existing.getDueDate() != null) {
                dueField.setText(existing.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            }
        }
        clearDueBox.addActionListener(e -> dueField.setEnabled(!clearDueBox.isSelected()));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
        buttons.setBackground(MaterialTheme.SURFACE);
        buttons.setBorder(new EmptyBorder(0, 24, 18, 24));
        MaterialButton cancel = MaterialButton.text("Cancel");
        MaterialButton save = MaterialButton.text(existing == null ? "Add" : "Save");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> onSave());
        getRootPane().setDefaultButton(save);
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        pack();
        setLocationRelativeTo(owner);
    }

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label, JComponent field) {
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        JLabel l = new JLabel(label);
        l.setForeground(MaterialTheme.ON_SURFACE_MED);
        l.setFont(MaterialTheme.FONT_CAPTION);
        form.add(l, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        form.add(field, gc);
    }

    private void onSave() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task name can't be empty.", "Missing name", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Priority priority = (Priority) priorityCombo.getSelectedItem();
        boolean clear = clearDueBox.isSelected();
        LocalDate due = null;
        if (!clear && !dueField.getText().isBlank()) {
            try {
                due = LocalDate.parse(dueField.getText().trim(), DateTimeFormatter.ISO_LOCAL_DATE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Due date must look like yyyy-MM-dd.", "Invalid date", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }
        result = new Result(name, priority, due, clear);
        dispose();
    }

    public Optional<Result> result() {
        return Optional.ofNullable(result);
    }
}

import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Modal Add/Edit task dialog, styled with Material text fields, a
 * segmented priority picker and text buttons. Re-applies its colors if
 * the theme changes while it is open (e.g. the OS flips to dark mode).
 */
public final class TaskDialog extends JDialog {

    /** The validated result of a successful Save; empty if the dialog was cancelled. */
    public record Result(String name, Priority priority, LocalDate due, boolean clearDue) {}

    private Result result;
    private final RoundedTextField nameField = RoundedTextField.field(24, "e.g. Call the bank");
    private final SegmentedControl<Priority> priorityPicker = new SegmentedControl<>(List.of(
            SegmentedControl.Segment.text(Priority.NONE, "None"),
            SegmentedControl.Segment.text(Priority.LOW, "Low"),
            SegmentedControl.Segment.text(Priority.MEDIUM, "Medium"),
            SegmentedControl.Segment.text(Priority.HIGH, "High")), Priority.NONE);
    private final RoundedTextField dueField = RoundedTextField.field(10, "yyyy-MM-dd");
    private final MaterialCheckBox clearDueBox = MaterialCheckBox.labelled("No due date");

    private final JPanel form = new JPanel(new GridBagLayout());
    private final JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 4, 0));
    private final List<JLabel> labels = new ArrayList<>();
    private final Runnable themeListener = this::restyle;

    public TaskDialog(JFrame owner, String title, Task existing) {
        super(owner, title, true);
        setResizable(false);

        form.setBorder(new EmptyBorder(22, 24, 12, 24));
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(8, 6, 8, 6);
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gc, 0, "Task name", nameField, true);
        addRow(form, gc, 1, "Priority", priorityPicker, false);
        addRow(form, gc, 2, "Due date", dueField, true);

        gc.gridx = 1;
        gc.gridy = 3;
        gc.fill = GridBagConstraints.NONE;
        form.add(clearDueBox, gc);

        if (existing != null) {
            nameField.setText(existing.getName());
            priorityPicker.setSelectedValue(existing.getPriority());
            if (existing.getDueDate() != null) {
                dueField.setText(existing.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
            }
        }
        clearDueBox.addActionListener(e -> dueField.setEnabled(!clearDueBox.isSelected()));

        buttons.setBorder(new EmptyBorder(0, 24, 18, 24));
        MaterialButton cancel = MaterialButton.text("Cancel");
        MaterialButton save = MaterialButton.contained(existing == null ? "Add" : "Save");
        cancel.addActionListener(e -> dispose());
        save.addActionListener(e -> onSave());
        getRootPane().setDefaultButton(save);
        buttons.add(cancel);
        buttons.add(save);

        setLayout(new BorderLayout());
        add(form, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        restyle();
        pack();
        setLocationRelativeTo(owner);

        MaterialTheme.addChangeListener(themeListener);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                MaterialTheme.removeChangeListener(themeListener);
            }
        });
    }

    private void restyle() {
        getContentPane().setBackground(MaterialTheme.SURFACE);
        form.setBackground(MaterialTheme.SURFACE);
        buttons.setBackground(MaterialTheme.SURFACE);
        for (JLabel l : labels) {
            l.setForeground(MaterialTheme.ON_SURFACE_MED);
        }
        nameField.restyle();
        dueField.restyle();
        clearDueBox.setBackground(MaterialTheme.SURFACE);
    }

    private void addRow(JPanel form, GridBagConstraints gc, int row, String label,
                        java.awt.Component field, boolean stretch) {
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        JLabel l = new JLabel(label);
        l.setFont(MaterialTheme.FONT_CAPTION);
        labels.add(l);
        form.add(l, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = stretch ? GridBagConstraints.HORIZONTAL : GridBagConstraints.NONE;
        form.add(field, gc);
    }

    private void onSave() {
        String name = nameField.getText() == null ? "" : nameField.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Task name can't be empty.", "Missing name", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Priority priority = priorityPicker.getSelectedValue();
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

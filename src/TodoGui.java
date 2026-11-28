import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

/**
 * Desktop GUI for the to-do list, built on Swing (JDK standard library
 * only — no new dependency). It is a thin view over the same
 * {@link TaskBoard} / {@link TaskStorage} used by the CLI, so the GUI and
 * the command line share one file format and can be used interchangeably
 * against the same {@code ~/.todo-cli/tasks.csv}.
 *
 * Launched with: {@code todo gui}
 *
 * The look is a small, hand-rolled "flat" theme layered on top of Nimbus
 * (the JDK's own modern-ish built-in look and feel) rather than a
 * third-party library such as FlatLaf, so the project keeps its
 * dependency-free, standard-library-only build.
 */
public final class TodoGui {

    // ---- palette: a small flat, modern accent palette ----
    private static final Color BG = Color.decode("#F7F8FA");
    private static final Color SURFACE = Color.WHITE;
    private static final Color BORDER = Color.decode("#E3E6EB");
    private static final Color TEXT = Color.decode("#1F2430");
    private static final Color MUTED = Color.decode("#8A91A0");
    private static final Color ACCENT = Color.decode("#4F46E5");
    private static final Color ACCENT_DARK = Color.decode("#4338CA");
    private static final Color DANGER = Color.decode("#DC2626");
    private static final Color SUCCESS = Color.decode("#16A34A");
    private static final Color HIGH_C = Color.decode("#DC2626");
    private static final Color MED_C = Color.decode("#D97706");
    private static final Color LOW_C = Color.decode("#0891B2");
    private static final Color ROW_STRIPE = Color.decode("#FBFBFD");
    private static final Color OVERDUE_BG = Color.decode("#FEF2F2");
    private static final Color SELECTION = Color.decode("#EEF0FF");

    private final TaskBoard board;
    private final JFrame frame;
    private final TaskTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<TaskTableModel> sorter;
    private final JLabel statusLabel;
    private final JTextField searchField;
    private final JComboBox<TaskBoard.Filter> filterCombo;

    private TodoGui(TaskBoard board) {
        this.board = board;

        applyFlatTheme();

        frame = new JFrame("To-Do List");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                quit();
            }
        });
        frame.getContentPane().setBackground(BG);
        frame.setLayout(new BorderLayout());

        tableModel = new TaskTableModel();
        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);
        styleTable();

        searchField = buildSearchField();
        filterCombo = buildFilterCombo();
        statusLabel = new JLabel();
        statusLabel.setForeground(MUTED);
        statusLabel.setBorder(new EmptyBorder(8, 16, 8, 16));

        frame.add(buildToolbar(), BorderLayout.NORTH);
        frame.add(buildTablePanel(), BorderLayout.CENTER);
        frame.add(statusLabel, BorderLayout.SOUTH);

        frame.setMinimumSize(new Dimension(760, 420));
        frame.setSize(920, 560);
        frame.setLocationRelativeTo(null);

        installKeyBindings();
        refresh();
    }

    /** Entry point used by Main for `todo gui`. Builds the board, then shows the window on the EDT. */
    public static void launch() {
        TaskStorage storage = new TaskStorage(TaskStorage.defaultLocation());
        TaskBoard board = new TaskBoard(storage);
        try {
            board.load();
        } catch (IOException e) {
            System.err.println("Warning: could not read saved tasks (" + e.getMessage() + "). Starting fresh.");
        }
        SwingUtilities.invokeLater(() -> new TodoGui(board).frame.setVisible(true));
    }

    // ---- theme ----

    /**
     * Builds a light, flat theme on top of Nimbus (the JDK's built-in
     * look and feel) by overriding its color keys, instead of pulling in a
     * third-party look-and-feel library. Falls back to the platform
     * default quietly if Nimbus isn't available for some reason.
     */
    private static void applyFlatTheme() {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        try {
            UIManager.put("nimbusBase", ACCENT);
            UIManager.put("nimbusBlueGrey", Color.decode("#D8DAE3"));
            UIManager.put("control", BG);
            UIManager.put("info", SURFACE);
            UIManager.put("nimbusLightBackground", SURFACE);
            UIManager.put("text", TEXT);
            UIManager.put("nimbusSelectionBackground", SELECTION);
            UIManager.put("nimbusSelectedText", TEXT);
            UIManager.put("nimbusFocus", ACCENT);
            UIManager.put("nimbusOrange", ACCENT); // progress/selected accents
            UIManager.put("Table.showGrid", false);
            UIManager.put("defaultFont", new Font(Font.SANS_SERIF, Font.PLAIN, 13));
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
            // Keep going with whatever default L&F the platform provides.
        }
    }

    // ---- layout builders ----

    private JComponent buildToolbar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBorder(new EmptyBorder(14, 16, 14, 16));
        bar.setBackground(BG);

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        JButton addBtn = pillButton("+  Add task", ACCENT, Color.WHITE);
        addBtn.addActionListener(e -> openAddDialog());
        JButton editBtn = pillButton("Edit", SURFACE, TEXT);
        editBtn.addActionListener(e -> openEditDialog());
        JButton toggleBtn = pillButton("Toggle done", SURFACE, TEXT);
        toggleBtn.addActionListener(e -> toggleSelected());
        JButton deleteBtn = pillButton("Delete", SURFACE, DANGER);
        deleteBtn.addActionListener(e -> deleteSelected());
        JButton clearDoneBtn = pillButton("Clear completed", SURFACE, TEXT);
        clearDoneBtn.addActionListener(e -> clearCompleted());

        left.add(addBtn);
        left.add(editBtn);
        left.add(toggleBtn);
        left.add(deleteBtn);
        left.add(clearDoneBtn);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);
        right.add(new JLabel("Show:"));
        right.add(filterCombo);
        right.add(searchField);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(BG);
        wrap.add(bar, BorderLayout.CENTER);
        wrap.add(divider(), BorderLayout.SOUTH);
        return wrap;
    }

    private JComponent buildTablePanel() {
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(new EmptyBorder(0, 16, 12, 16));
        scroll.getViewport().setBackground(SURFACE);
        scroll.setBackground(BG);
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG);
        card.setBorder(new EmptyBorder(0, 0, 0, 0));
        card.add(scroll, BorderLayout.CENTER);
        return card;
    }

    private JComponent divider() {
        JPanel p = new JPanel();
        p.setPreferredSize(new Dimension(10, 1));
        p.setBackground(BORDER);
        return p;
    }

    private JTextField buildSearchField() {
        JTextField field = new JTextField(16);
        field.putClientProperty("JTextField.placeholderText", "Search tasks…");
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER, 1, true),
                new EmptyBorder(6, 10, 6, 10)));
        field.getDocument().addDocumentListener(new SimpleDocListener(this::applySearch));
        return field;
    }

    private JComboBox<TaskBoard.Filter> buildFilterCombo() {
        JComboBox<TaskBoard.Filter> combo = new JComboBox<>(TaskBoard.Filter.values());
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                           boolean isSelected, boolean cellHasFocus) {
                String label = switch ((TaskBoard.Filter) value) {
                    case ALL -> "All";
                    case PENDING -> "Pending";
                    case DONE -> "Completed";
                };
                return super.getListCellRendererComponent(list, label, index, isSelected, cellHasFocus);
            }
        });
        combo.addActionListener(e -> applySearch());
        return combo;
    }

    private void styleTable() {
        table.setRowHeight(30);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXT);
        table.setBackground(SURFACE);
        table.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        table.getTableHeader().setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        table.getTableHeader().setBackground(SURFACE);
        table.getTableHeader().setForeground(MUTED);
        table.getTableHeader().setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        table.getTableHeader().setPreferredSize(new Dimension(0, 34));
        table.setDefaultRenderer(Object.class, new TaskRowRenderer());

        table.getColumnModel().getColumn(0).setMaxWidth(50);  // done checkbox
        table.getColumnModel().getColumn(0).setPreferredWidth(44);
        table.getColumnModel().getColumn(1).setMaxWidth(60);  // id
        table.getColumnModel().getColumn(1).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(360); // name
        table.getColumnModel().getColumn(3).setPreferredWidth(90);  // priority
        table.getColumnModel().getColumn(4).setPreferredWidth(120); // due

        table.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(new JCheckBox()));
        table.getColumnModel().getColumn(0).setCellRenderer((t, value, isSelected, hasFocus, row, column) -> {
            JCheckBox box = new JCheckBox();
            box.setHorizontalAlignment(SwingConstants.CENTER);
            box.setSelected(Boolean.TRUE.equals(value));
            box.setOpaque(true);
            box.setBackground(rowBackground(row, isSelected));
            return box;
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && table.getSelectedRow() >= 0
                        && table.columnAtPoint(e.getPoint()) != 0) {
                    openEditDialog();
                }
            }
        });

        tableModel.addTableModelListener(e -> {
            if (e.getColumn() == 0 && e.getFirstRow() >= 0) {
                Task t = tableModel.taskAt(e.getFirstRow());
                boolean newVal = Boolean.TRUE.equals(tableModel.getValueAt(e.getFirstRow(), 0));
                if (t.getIsDone() != newVal) {
                    if (newVal) board.markDone(t.getId()); else board.markUndone(t.getId());
                    persist();
                    refresh();
                }
            }
        });
    }

    private void installKeyBindings() {
        InputMap im = table.getInputMap(JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap am = table.getActionMap();
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_DELETE, 0), "delete-task");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_BACK_SPACE, 0), "delete-task");
        am.put("delete-task", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { deleteSelected(); }
        });

        JRootPane root = frame.getRootPane();
        root.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW)
                .put(KeyStroke.getKeyStroke(KeyEvent.VK_N, Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx()), "new-task");
        root.getActionMap().put("new-task", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { openAddDialog(); }
        });
    }

    // ---- actions ----

    private void applySearch() {
        String text = searchField.getText();
        TaskBoard.Filter filter = (TaskBoard.Filter) filterCombo.getSelectedItem();
        tableModel.setFilter(filter == null ? TaskBoard.Filter.ALL : filter);
        if (text == null || text.isBlank()) {
            sorter.setRowFilter(null);
        } else {
            String needle = text.trim().toLowerCase();
            sorter.setRowFilter(new RowFilter<TaskTableModel, Integer>() {
                @Override
                public boolean include(Entry<? extends TaskTableModel, ? extends Integer> entry) {
                    Task t = entry.getModel().taskAt(entry.getIdentifier());
                    return t.getName().toLowerCase().contains(needle);
                }
            });
        }
        refresh();
    }

    private void refresh() {
        tableModel.reload();
        long pending = board.getTasks(TaskBoard.Filter.PENDING, TaskBoard.Sort.NONE).size();
        long done = board.getTasks(TaskBoard.Filter.DONE, TaskBoard.Sort.NONE).size();
        statusLabel.setText(String.format("%d pending · %d completed · %d total      Saved to %s",
                pending, done, board.size(), TaskStorage.defaultLocation()));
    }

    private void persist() {
        try {
            board.save();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not save tasks:\n" + e.getMessage(),
                    "Save failed", JOptionPane.ERROR_MESSAGE);
        }
    }

    private Optional<Task> selectedTask() {
        int viewRow = table.getSelectedRow();
        if (viewRow < 0) return Optional.empty();
        int modelRow = table.convertRowIndexToModel(viewRow);
        return Optional.of(tableModel.taskAt(modelRow));
    }

    private void openAddDialog() {
        TaskDialog dialog = new TaskDialog(frame, "Add task", null);
        dialog.setVisible(true);
        dialog.result().ifPresent(r -> {
            board.addTask(r.name, r.priority, r.due);
            persist();
            refresh();
        });
    }

    private void openEditDialog() {
        Optional<Task> sel = selectedTask();
        if (sel.isEmpty()) {
            flashStatus("Select a task to edit first.");
            return;
        }
        Task t = sel.get();
        TaskDialog dialog = new TaskDialog(frame, "Edit task #" + t.getId(), t);
        dialog.setVisible(true);
        dialog.result().ifPresent(r -> {
            board.editTask(t.getId(), r.name, r.priority, r.due, r.clearDue);
            persist();
            refresh();
        });
    }

    private void toggleSelected() {
        selectedTask().ifPresentOrElse(t -> {
            if (t.getIsDone()) board.markUndone(t.getId()); else board.markDone(t.getId());
            persist();
            refresh();
        }, () -> flashStatus("Select a task to toggle first."));
    }

    private void deleteSelected() {
        selectedTask().ifPresentOrElse(t -> {
            int confirm = JOptionPane.showConfirmDialog(frame,
                    "Delete task #" + t.getId() + " “" + t.getName() + "”?",
                    "Delete task", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm == JOptionPane.YES_OPTION) {
                board.removeTask(t.getId());
                persist();
                refresh();
            }
        }, () -> flashStatus("Select a task to delete first."));
    }

    private void clearCompleted() {
        int confirm = JOptionPane.showConfirmDialog(frame,
                "Remove every completed task? This can't be undone.",
                "Clear completed", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            board.clearCompleted();
            persist();
            refresh();
        }
    }

    private void quit() {
        persist();
        frame.dispose();
    }

    private void flashStatus(String message) {
        String prev = statusLabel.getText();
        statusLabel.setText(message);
        statusLabel.setForeground(ACCENT_DARK);
        Timer t = new Timer(1600, e -> {
            statusLabel.setForeground(MUTED);
            refresh();
        });
        t.setRepeats(false);
        t.start();
    }

    // ---- small flat UI helpers ----

    private static JButton pillButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = bg;
                if (getModel().isPressed()) {
                    fill = bg.darker();
                } else if (getModel().isRollover()) {
                    fill = bg == SURFACE ? BG : bg.brighter();
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                if (bg == SURFACE) {
                    g2.setColor(BORDER);
                    g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 14, 14);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(fg);
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 12));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setBorder(new EmptyBorder(8, 16, 8, 16));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private Color rowBackground(int row, boolean isSelected) {
        if (isSelected) return SELECTION;
        Task t = tableModel.taskAt(table.convertRowIndexToModel(row));
        if (t.isOverdue()) return OVERDUE_BG;
        return (row % 2 == 0) ? SURFACE : ROW_STRIPE;
    }

    /** Renders priority-colored, overdue-highlighted, strikethrough-when-done rows. */
    private final class TaskRowRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
            JLabel label = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
            int modelRow = tbl.convertRowIndexToModel(row);
            Task t = tableModel.taskAt(modelRow);
            label.setBorder(new EmptyBorder(0, 10, 0, 10));
            label.setBackground(rowBackground(row, isSelected));
            label.setOpaque(true);

            int modelCol = tbl.convertColumnIndexToModel(column);
            switch (modelCol) {
                case 2 -> { // name
                    String text = String.valueOf(value);
                    label.setText(t.getIsDone() ? "<html><strike>" + escape(text) + "</strike></html>" : text);
                    label.setForeground(t.getIsDone() ? MUTED : TEXT);
                }
                case 3 -> { // priority
                    label.setForeground(switch (t.getPriority()) {
                        case HIGH -> HIGH_C;
                        case MEDIUM -> MED_C;
                        case LOW -> LOW_C;
                        case NONE -> MUTED;
                    });
                    label.setFont(label.getFont().deriveFont(Font.BOLD));
                }
                case 4 -> { // due
                    label.setForeground(t.isOverdue() ? DANGER : TEXT);
                }
                default -> label.setForeground(TEXT);
            }
            return label;
        }

        private String escape(String s) {
            return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
        }
    }

    /** Table model that reads straight from the shared {@link TaskBoard}; the board stays the source of truth. */
    private final class TaskTableModel extends AbstractTableModel {
        private static final String[] COLS = {"", "ID", "Name", "Priority", "Due"};
        private List<Task> rows = List.of();
        private TaskBoard.Filter filter = TaskBoard.Filter.ALL;

        void setFilter(TaskBoard.Filter f) { this.filter = f; }

        void reload() {
            rows = board.getTasks(filter, TaskBoard.Sort.NONE);
            fireTableDataChanged();
        }

        Task taskAt(int modelRow) { return rows.get(modelRow); }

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
                // Handled via the TableModelListener registered in styleTable(),
                // which needs the "old" task state, so just fire the change here.
                fireTableCellUpdated(rowIndex, columnIndex);
            }
        }
    }

    /** Add/Edit task modal. Validates the due-date text before returning a result. */
    private static final class TaskDialog extends JDialog {
        record Result(String name, Priority priority, LocalDate due, boolean clearDue) {}

        private Result result;
        private final JTextField nameField = new JTextField(24);
        private final JComboBox<Priority> priorityCombo = new JComboBox<>(Priority.values());
        private final JTextField dueField = new JTextField(10);
        private final JCheckBox clearDueBox = new JCheckBox("No due date");

        TaskDialog(JFrame owner, String title, Task existing) {
            super(owner, title, true);
            setResizable(false);
            getContentPane().setBackground(SURFACE);
            JPanel form = new JPanel(new GridBagLayout());
            form.setBackground(SURFACE);
            form.setBorder(new EmptyBorder(20, 24, 12, 24));
            GridBagConstraints gc = new GridBagConstraints();
            gc.insets = new Insets(6, 6, 6, 6);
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

            gc.gridx = 1; gc.gridy = 3;
            form.add(clearDueBox, gc);

            if (existing != null) {
                nameField.setText(existing.getName());
                priorityCombo.setSelectedItem(existing.getPriority());
                if (existing.getDueDate() != null) {
                    dueField.setText(existing.getDueDate().format(DateTimeFormatter.ISO_LOCAL_DATE));
                }
            }
            clearDueBox.addActionListener(e -> dueField.setEnabled(!clearDueBox.isSelected()));

            JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            buttons.setBackground(SURFACE);
            buttons.setBorder(new EmptyBorder(0, 24, 18, 24));
            JButton cancel = pillButton("Cancel", SURFACE, TEXT);
            JButton save = pillButton(existing == null ? "Add" : "Save", ACCENT, Color.WHITE);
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
            gc.gridx = 0; gc.gridy = row; gc.weightx = 0;
            JLabel l = new JLabel(label);
            l.setForeground(MUTED);
            form.add(l, gc);
            gc.gridx = 1; gc.weightx = 1;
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

        Optional<Result> result() { return Optional.ofNullable(result); }
    }

    /** Minimal DocumentListener that runs the same callback for insert/remove/change. */
    private static final class SimpleDocListener implements javax.swing.event.DocumentListener {
        private final Runnable callback;
        SimpleDocListener(Runnable callback) { this.callback = callback; }
        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { callback.run(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { callback.run(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { callback.run(); }
    }
}

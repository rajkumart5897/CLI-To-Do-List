import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.Optional;

/**
 * The main application window: a Material 2 "top app bar" (title + live
 * search + filter), a row of contextual text-button actions, a single
 * elevated card holding the task table, a floating action button for
 * adding tasks, and a status bar. It's a thin view over a shared
 * {@link TaskBoard}, which stays the single source of truth and is saved
 * to disk after every mutation.
 */
public final class MainWindow {
    private final TaskBoard board;
    private final JFrame frame;
    private final TaskTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<TaskTableModel> sorter;
    private final JLabel statusLabel;
    private final RoundedTextField searchField;
    private final JComboBox<TaskBoard.Filter> filterCombo;

    public MainWindow(TaskBoard board) {
        this.board = board;

        frame = new JFrame("To-Do List");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { quit(); }
        });
        frame.getContentPane().setBackground(MaterialTheme.BACKGROUND);
        frame.setLayout(new BorderLayout());

        tableModel = new TaskTableModel(board);
        table = new JTable(tableModel);
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        searchField = new RoundedTextField(16, "Search tasks…");
        filterCombo = buildFilterCombo();
        statusLabel = new JLabel();
        statusLabel.setForeground(MaterialTheme.ON_SURFACE_MED);
        statusLabel.setFont(MaterialTheme.FONT_CAPTION);
        statusLabel.setBorder(new EmptyBorder(8, 20, 8, 20));

        styleTable();
        searchField.getDocument().addDocumentListener(new SimpleDocListener(this::applySearch));

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(MaterialTheme.BACKGROUND);
        top.add(buildAppBar(), BorderLayout.NORTH);
        top.add(buildActionRow(), BorderLayout.SOUTH);

        frame.add(top, BorderLayout.NORTH);
        frame.add(buildContent(), BorderLayout.CENTER);
        frame.add(buildStatusBar(), BorderLayout.SOUTH);

        frame.setMinimumSize(new Dimension(780, 440));
        frame.setSize(960, 600);
        frame.setLocationRelativeTo(null);

        installKeyBindings();
        refresh();
    }

    public void show() {
        frame.setVisible(true);
    }

    // ---- layout: app bar ----

    private JComponent buildAppBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(MaterialTheme.PRIMARY);
                g2.fillRect(0, 0, getWidth(), getHeight());
                // 4dp elevation: a soft shadow along the bottom edge only.
                for (int i = 0; i < 4; i++) {
                    g2.setColor(new Color(0, 0, 0, 10 - i * 2));
                    g2.fillRect(0, getHeight() + i, getWidth(), 1);
                }
                g2.dispose();
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(14, 20, 14, 20));
        bar.setPreferredSize(new Dimension(0, 64));

        JLabel title = new JLabel("To-Do List");
        title.setForeground(MaterialTheme.ON_PRIMARY);
        title.setFont(MaterialTheme.FONT_TITLE);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        filterCombo.setMaximumRowCount(3);
        right.add(filterCombo);
        right.add(searchField);

        bar.add(title, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildActionRow() {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
        row.setBackground(MaterialTheme.BACKGROUND);
        row.setBorder(new MatteBorder(0, 0, 1, 0, MaterialTheme.DIVIDER));

        MaterialButton editBtn = MaterialButton.text("Edit");
        editBtn.addActionListener(e -> openEditDialog());
        MaterialButton toggleBtn = MaterialButton.text("Toggle done");
        toggleBtn.addActionListener(e -> toggleSelected());
        MaterialButton deleteBtn = MaterialButton.danger("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());
        MaterialButton clearDoneBtn = MaterialButton.text("Clear completed");
        clearDoneBtn.addActionListener(e -> clearCompleted());

        row.add(editBtn);
        row.add(toggleBtn);
        row.add(deleteBtn);
        row.add(clearDoneBtn);
        return row;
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

    // ---- layout: content card + FAB ----

    private JComponent buildContent() {
        JPanel card = new ElevatedCard();
        card.setLayout(new BorderLayout());
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(MaterialTheme.SURFACE);
        card.add(scroll, BorderLayout.CENTER);

        MaterialButton fab = MaterialButton.fab("Add task");
        fab.addActionListener(e -> openAddDialog());

        JLayeredPane layered = new JLayeredPane();
        layered.setLayout(null);
        layered.add(card, JLayeredPane.DEFAULT_LAYER);
        layered.add(fab, JLayeredPane.PALETTE_LAYER);
        layered.addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                int w = layered.getWidth();
                int h = layered.getHeight();
                card.setBounds(16, 16, Math.max(0, w - 32), Math.max(0, h - 32));
                fab.setBounds(w - 24 - 52, h - 24 - 52, 52, 52);
            }
        });

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(MaterialTheme.BACKGROUND);
        wrap.add(layered, BorderLayout.CENTER);
        return wrap;
    }

    private JComponent buildStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(MaterialTheme.BACKGROUND);
        bar.setBorder(new MatteBorder(1, 0, 0, 0, MaterialTheme.DIVIDER));
        bar.add(statusLabel, BorderLayout.WEST);
        return bar;
    }

    // ---- table styling & wiring ----

    private void styleTable() {
        table.setRowHeight(32);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setSelectionBackground(MaterialTheme.SELECTION_TINT);
        table.setSelectionForeground(MaterialTheme.ON_SURFACE_HIGH);
        table.setBackground(MaterialTheme.SURFACE);
        table.setFont(MaterialTheme.FONT_BODY);
        table.getTableHeader().setFont(MaterialTheme.FONT_BUTTON);
        table.getTableHeader().setBackground(MaterialTheme.SURFACE);
        table.getTableHeader().setForeground(MaterialTheme.ON_SURFACE_MED);
        table.getTableHeader().setBorder(new MatteBorder(0, 0, 1, 0, MaterialTheme.DIVIDER));
        table.getTableHeader().setPreferredSize(new Dimension(0, 36));

        TaskRowRenderer rowRenderer = new TaskRowRenderer(tableModel);
        table.setDefaultRenderer(Object.class, rowRenderer);

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(0).setPreferredWidth(44);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(380);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);

        table.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(new JCheckBox()));
        table.getColumnModel().getColumn(0).setCellRenderer(new DoneCheckBoxRenderer(rowRenderer));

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
        return Optional.of(tableModel.taskAt(table.convertRowIndexToModel(viewRow)));
    }

    private void openAddDialog() {
        TaskDialog dialog = new TaskDialog(frame, "Add task", null);
        dialog.setVisible(true);
        dialog.result().ifPresent(r -> {
            board.addTask(r.name(), r.priority(), r.due());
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
            board.editTask(t.getId(), r.name(), r.priority(), r.due(), r.clearDue());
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
        statusLabel.setText(message);
        statusLabel.setForeground(MaterialTheme.PRIMARY_VARIANT);
        Timer t = new Timer(1600, e -> {
            statusLabel.setForeground(MaterialTheme.ON_SURFACE_MED);
            refresh();
        });
        t.setRepeats(false);
        t.start();
    }

    /** A white, rounded, 1dp-elevated surface — the card the task table sits in. */
    private static final class ElevatedCard extends JPanel {
        ElevatedCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            MaterialTheme.paintElevation(g2, 0, 0, getWidth(), getHeight(), 10, 2);
            g2.setColor(MaterialTheme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * The main application window: a Material 2 "top app bar" (title, a
 * segmented show-filter, live search, and the Light/Dark/System theme
 * toggle), a row of contextual text-button actions, a single elevated
 * card holding the task table, a floating action button for adding
 * tasks, and a status bar. It's a thin view over a shared
 * {@link TaskBoard}, which stays the single source of truth and is saved
 * to disk after every mutation.
 *
 * <p>Custom-painted pieces read their colors from {@link MaterialTheme}
 * when they paint; everything given an explicit color (panel backgrounds,
 * the table) is re-colored by {@link #restyle()}, which runs on every
 * theme change.
 */
public final class MainWindow {
    private TaskBoard board;
    private final JFrame frame;
    private final TaskTableModel tableModel;
    private final JTable table;
    private final TableRowSorter<TaskTableModel> sorter;
    private final JLabel statusLabel;
    private final RoundedTextField searchField;
    private final SegmentedControl<TaskBoard.Filter> filterControl;
    private final SegmentedControl<MaterialTheme.Mode> themeToggle;
    private final MaterialButton accountButton = MaterialButton.text("Settings");

    // Surfaces that restyle() re-colors when the theme changes.
    private final JPanel top = new JPanel(new BorderLayout());
    private final JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 6));
    private final JPanel statusBar = new JPanel(new BorderLayout());
    private final JPanel contentWrap = new JPanel(new BorderLayout());
    private final JLabel titleLabel = new JLabel("To-Do List");
    private JScrollPane scroll;

    public MainWindow(TaskBoard board) {
        this.board = board;

        frame = new JFrame("To-Do List");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.addWindowListener(new WindowAdapter() {
            @Override public void windowClosing(WindowEvent e) { quit(); }
        });
        frame.setLayout(new BorderLayout());

        tableModel = new TaskTableModel(board);
        table = new JTable(tableModel) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (getRowCount() == 0) {
                    paintEmptyState((Graphics2D) g.create(), getVisibleRect());
                }
            }
        };
        sorter = new TableRowSorter<>(tableModel);
        table.setRowSorter(sorter);

        searchField = RoundedTextField.search(16, "Search tasks");
        filterControl = buildFilterControl();
        themeToggle = buildThemeToggle();
        statusLabel = new JLabel();
        statusLabel.setFont(MaterialTheme.FONT_CAPTION);
        statusLabel.setBorder(new EmptyBorder(8, 24, 12, 24));

        styleTable();
        searchField.getDocument().addDocumentListener(new SimpleDocListener(this::applySearch));

        top.add(buildAppBar(), BorderLayout.NORTH);
        top.add(buildActionRow(), BorderLayout.SOUTH);

        frame.add(top, BorderLayout.NORTH);
        frame.add(buildContent(), BorderLayout.CENTER);
        frame.add(buildStatusBar(), BorderLayout.SOUTH);

        UiScale.fitToScreen(frame, 960, 600, 780, 440);
        frame.setLocationRelativeTo(null);

        installKeyBindings();
        restyle();
        MaterialTheme.addChangeListener(this::restyle);
        refresh();
    }

    public void show() {
        frame.setVisible(true);
        // Start with focus on the list, not on whichever control comes first
        // (which would show a keyboard-focus ring on the filter at startup).
        SwingUtilities.invokeLater(table::requestFocusInWindow);
    }

    // ---- layout: app bar ----

    private JComponent buildAppBar() {
        JPanel bar = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                g.setColor(MaterialTheme.SURFACE);
                g.fillRect(0, 0, getWidth(), getHeight());
                g.setColor(MaterialTheme.DIVIDER);
                g.fillRect(0, getHeight() - 1, getWidth(), 1);
            }
        };
        bar.setOpaque(false);
        bar.setBorder(new EmptyBorder(0, 20, 0, 20));
        bar.setPreferredSize(new Dimension(0, 68));

        titleLabel.setFont(MaterialTheme.FONT_TITLE);
        JPanel left = new JPanel(new GridBagLayout());
        left.setOpaque(false);
        GridBagConstraints lc = new GridBagConstraints();
        lc.insets = new Insets(0, 0, 0, 12);
        left.add(new BrandMark(), lc);
        lc.insets = new Insets(0, 0, 0, 0);
        left.add(titleLabel, lc);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints rc = new GridBagConstraints();
        rc.insets = new Insets(0, 0, 0, 14);
        right.add(filterControl, rc);
        right.add(searchField, rc);
        accountButton.addActionListener(e -> openSettings());
        right.add(accountButton, rc);
        rc.insets = new Insets(0, 0, 0, 0);
        right.add(themeToggle, rc);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private JComponent buildActionRow() {
        actionRow.setBorder(new EmptyBorder(6, 12, 0, 12));

        MaterialButton editBtn = MaterialButton.text("Edit");
        editBtn.addActionListener(e -> openEditDialog());
        MaterialButton toggleBtn = MaterialButton.text("Toggle done");
        toggleBtn.addActionListener(e -> toggleSelected());
        MaterialButton deleteBtn = MaterialButton.danger("Delete");
        deleteBtn.addActionListener(e -> deleteSelected());
        MaterialButton clearDoneBtn = MaterialButton.text("Clear completed");
        clearDoneBtn.addActionListener(e -> clearCompleted());

        actionRow.add(editBtn);
        actionRow.add(toggleBtn);
        actionRow.add(deleteBtn);
        actionRow.add(clearDoneBtn);
        return actionRow;
    }

    private SegmentedControl<TaskBoard.Filter> buildFilterControl() {
        SegmentedControl<TaskBoard.Filter> control = new SegmentedControl<>(List.of(
                SegmentedControl.Segment.text(TaskBoard.Filter.ALL, "All"),
                SegmentedControl.Segment.text(TaskBoard.Filter.PENDING, "Pending"),
                SegmentedControl.Segment.text(TaskBoard.Filter.DONE, "Completed")), TaskBoard.Filter.ALL);
        control.setAccessibleName("Show tasks");
        control.addChangeListener(f -> applySearch());
        return control;
    }

    /** Light / Dark / System. Applies the change live and remembers it for next launch. */
    private SegmentedControl<MaterialTheme.Mode> buildThemeToggle() {
        SegmentedControl<MaterialTheme.Mode> toggle = new SegmentedControl<>(List.of(
                SegmentedControl.Segment.icon(MaterialTheme.Mode.LIGHT, SegmentedControl.SUN, "Light theme"),
                SegmentedControl.Segment.icon(MaterialTheme.Mode.DARK, SegmentedControl.MOON, "Dark theme"),
                SegmentedControl.Segment.icon(MaterialTheme.Mode.SYSTEM, SegmentedControl.MONITOR,
                        "Match system theme")), MaterialTheme.getMode());
        toggle.setAccessibleName("Theme");
        toggle.addChangeListener(mode -> {
            MaterialTheme.setMode(mode);
            GuiSettings.saveThemeMode(mode);
        });
        return toggle;
    }

    /** Re-applies every explicitly-set color after a theme change. */
    private void restyle() {
        frame.getContentPane().setBackground(MaterialTheme.BACKGROUND);
        top.setBackground(MaterialTheme.BACKGROUND);
        actionRow.setBackground(MaterialTheme.BACKGROUND);
        statusBar.setBackground(MaterialTheme.BACKGROUND);
        contentWrap.setBackground(MaterialTheme.BACKGROUND);
        titleLabel.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        statusLabel.setForeground(MaterialTheme.ON_SURFACE_MED);
        searchField.restyle();

        scroll.setBackground(MaterialTheme.SURFACE);
        scroll.getViewport().setBackground(MaterialTheme.SURFACE);
        table.setBackground(MaterialTheme.SURFACE);
        table.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        table.setSelectionBackground(MaterialTheme.SELECTION_TINT);
        table.setSelectionForeground(MaterialTheme.ON_SURFACE_HIGH);
        table.getTableHeader().setBackground(MaterialTheme.SURFACE);
        table.getTableHeader().setForeground(MaterialTheme.ON_SURFACE_MED);
        table.getTableHeader().setOpaque(true);
        frame.repaint();
    }

    private void paintEmptyState(Graphics2D g2, Rectangle area) {
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setFont(MaterialTheme.FONT_BODY);
        g2.setColor(MaterialTheme.ON_SURFACE_DISABLED);
        String msg = board.size() == 0
                ? "No tasks yet. Press + to add your first one."
                : "No tasks match your search or filter.";
        FontMetrics fm = g2.getFontMetrics();
        int x = area.x + (area.width - fm.stringWidth(msg)) / 2;
        int y = area.y + Math.max(fm.getHeight() * 2, area.height / 3);
        g2.drawString(msg, x, y);
        g2.dispose();
    }

    // ---- layout: content card + FAB ----

    private JComponent buildContent() {
        JPanel card = new ElevatedCard();
        card.setLayout(new BorderLayout());
        scroll = new JScrollPane(table);
        scroll.setVerticalScrollBar(new ThinScrollBar(JScrollBar.VERTICAL));
        scroll.setHorizontalScrollBar(new ThinScrollBar(JScrollBar.HORIZONTAL));
        scroll.setBorder(BorderFactory.createEmptyBorder());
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
                card.setBounds(20, 12, Math.max(0, w - 40), Math.max(0, h - 24));
                fab.setBounds(w - 20 - 56 - 12, h - 12 - 56 - 12, 56, 56);
            }
        });

        contentWrap.add(layered, BorderLayout.CENTER);
        return contentWrap;
    }

    private JComponent buildStatusBar() {
        statusBar.add(statusLabel, BorderLayout.WEST);
        return statusBar;
    }

    // ---- table styling & wiring ----

    private void styleTable() {
        table.setRowHeight(40);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setFillsViewportHeight(true);
        table.setFont(MaterialTheme.FONT_BODY);
        table.getTableHeader().setReorderingAllowed(false);
        table.getTableHeader().setDefaultRenderer(new HeaderRenderer());
        table.getTableHeader().setPreferredSize(new Dimension(0, 40));

        TaskRowRenderer rowRenderer = new TaskRowRenderer(tableModel);

        table.getColumnModel().getColumn(0).setMaxWidth(56);
        table.getColumnModel().getColumn(0).setPreferredWidth(52);
        table.getColumnModel().getColumn(1).setMaxWidth(60);
        table.getColumnModel().getColumn(1).setPreferredWidth(50);
        table.getColumnModel().getColumn(2).setPreferredWidth(380);
        table.getColumnModel().getColumn(3).setPreferredWidth(90);
        table.getColumnModel().getColumn(4).setPreferredWidth(130);

        // Renderers are set per column, not as the table's default: when the
        // look and feel is rebuilt for a theme switch, Nimbus's table UI
        // discards the table's default renderers, but leaves column ones alone.
        for (int c = 1; c < table.getColumnCount(); c++) {
            table.getColumnModel().getColumn(c).setCellRenderer(rowRenderer);
        }
        table.getColumnModel().getColumn(0).setCellEditor(new DefaultCellEditor(MaterialCheckBox.forTableEditor()));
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
        tableModel.setFilter(filterControl.getSelectedValue());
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
        Optional<OAuthProvider.Identity> identity = AuthSession.current();
        String who = identity.map(id -> "Signed in as " + AuthSession.describe(id) + "      ").orElse("");
        statusLabel.setText(String.format("%s%d pending · %d completed · %d total      Saved to %s",
                who, pending, done, board.size(), AuthSession.currentTaskFile()));
        accountButton.setText("⚙ " + identity.map(id -> shortName(id)).orElse("Sign in"));
    }

    private static String shortName(OAuthProvider.Identity identity) {
        String who = identity.displayName() != null ? identity.displayName()
                : identity.email() != null ? identity.email() : identity.id();
        return who.length() > 16 ? who.substring(0, 15) + "…" : who;
    }

    /** Opens the Settings screen, landing on Account first if nobody is signed in yet. */
    private void openSettings() {
        int initialTab = AuthSession.current().isEmpty() ? SettingsDialog.TAB_ACCOUNT : SettingsDialog.TAB_APPEARANCE;
        new SettingsDialog(frame, initialTab, this::onAccountChanged).setVisible(true);
    }

    /**
     * Called by {@link SettingsDialog} after a sign-in/out actually changed
     * the active identity: re-points this window at
     * {@link AuthSession#currentTaskFile()}, same file {@link TodoGui}
     * would have picked had the app just been (re)started signed in that
     * way, and reloads the table from it.
     */
    private void onAccountChanged() {
        TaskStorage storage = new TaskStorage(AuthSession.currentTaskFile());
        TaskBoard newBoard = new TaskBoard(storage);
        try {
            newBoard.load();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(frame, "Could not read tasks for this account:\n" + e.getMessage(),
                    "Switch account", JOptionPane.ERROR_MESSAGE);
            return;
        }
        switchBoard(newBoard);
    }

    /** Points this window at a different board in place -- the table, filter and search stay set up as they were. */
    private void switchBoard(TaskBoard newBoard) {
        this.board = newBoard;
        tableModel.retarget(newBoard);
        searchField.setText("");
        refresh();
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
                    "Delete task #" + t.getId() + " \"" + t.getName() + "\"?",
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

    /** The rounded, softly-elevated surface the task table sits in. */
    private static final class ElevatedCard extends JPanel {
        private static final int ARC = 16;

        ElevatedCard() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            MaterialTheme.paintElevation(g2, 0, 0, getWidth(), getHeight() - 1, ARC, 2);
            g2.setColor(MaterialTheme.SURFACE);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), ARC, ARC);
            g2.dispose();
            super.paintComponent(g);
        }

        /** Clips the table to the rounded shape so its corners aren't square. */
        @Override
        protected void paintChildren(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), ARC, ARC));
            super.paintChildren(g2);
            g2.dispose();
        }

        /** The 1px outline goes on last so the clipped children can't cover it. */
        @Override
        public void paint(Graphics g) {
            super.paint(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(MaterialTheme.DIVIDER);
            g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1, getHeight() - 1, ARC, ARC));
            g2.dispose();
        }
    }

    /** Table header: surface-colored, muted label text, a hairline underneath. */
    private static final class HeaderRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                         boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, false, false, row, column);
            setOpaque(true);
            setBackground(MaterialTheme.SURFACE);
            setForeground(MaterialTheme.ON_SURFACE_MED);
            setFont(MaterialTheme.FONT_BUTTON);
            setHorizontalAlignment(SwingConstants.LEADING);
            setBorder(BorderFactory.createCompoundBorder(
                    new MatteBorder(0, 0, 1, 0, MaterialTheme.DIVIDER),
                    new EmptyBorder(0, 10, 0, 10)));
            return this;
        }
    }

    /** A small rounded primary-colored tile with a check, next to the title. */
    private static final class BrandMark extends JComponent {
        BrandMark() {
            setPreferredSize(new Dimension(32, 32));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g2.setColor(MaterialTheme.PRIMARY);
            g2.fillRoundRect(0, 0, 32, 32, 10, 10);
            g2.setColor(MaterialTheme.ON_PRIMARY);
            g2.setStroke(new BasicStroke(2.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D tick = new Path2D.Float();
            tick.moveTo(9.5, 16.5);
            tick.lineTo(14, 21);
            tick.lineTo(22.5, 11.5);
            g2.draw(tick);
            g2.dispose();
        }
    }
}

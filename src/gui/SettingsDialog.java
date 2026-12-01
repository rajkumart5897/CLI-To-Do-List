import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * The GUI's one settings screen, covering what the CLI splits across
 * {@code todo config}, {@code todo auth}, {@code todo privacy} and
 * {@code todo terms}: Appearance (theme + display scale, see
 * {@link UiScale}/{@link UiScaleConfig}), Account (sign in/out, backed by
 * {@link LoginDialog} and {@link AuthSession}, plus the OAuth app
 * credentials {@link OAuthProvider} needs), and Legal (read-only
 * {@link LegalText}).
 *
 * <p>{@code onAccountChanged} is called after a successful sign-in or
 * sign-out so the caller (the main window) can point itself at
 * {@link AuthSession#currentTaskFile()} again -- see
 * {@link MainWindow#switchBoard}.
 */
public final class SettingsDialog extends JDialog {
    public static final int TAB_APPEARANCE = 0;
    public static final int TAB_ACCOUNT = 1;
    public static final int TAB_LEGAL = 2;

    private final Runnable onAccountChanged;
    private final Runnable themeListener = this::restyle;
    private final List<JLabel> highEmphasisLabels = new ArrayList<>();
    private final List<JLabel> medEmphasisLabels = new ArrayList<>();
    private final List<SurfaceCard> cards = new ArrayList<>();

    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel accountStatus = new JLabel();
    private final JLabel accountDetail = new JLabel(" ");
    private final JButton signInButton = new JButton("Sign in");
    private final JButton signOutButton = new JButton("Sign out");

    private final RoundedTextField googleClientId = RoundedTextField.field(18, "Google client ID");
    private final RoundedTextField googleClientSecret = RoundedTextField.field(18, "Google client secret");
    private final RoundedTextField githubClientId = RoundedTextField.field(18, "GitHub client ID");
    private final JLabel oauthSaveStatus = new JLabel(" ");

    private final JComboBox<String> scaleBox = new JComboBox<>(
            new String[] {"Automatic", "100%", "125%", "150%", "175%", "200%"});
    private final JLabel scaleStatus = new JLabel(" ");

    public SettingsDialog(JFrame owner, int initialTab, Runnable onAccountChanged) {
        super(owner, "Settings", true);
        this.onAccountChanged = onAccountChanged;
        setResizable(false);

        tabs.addTab("Appearance", scrollable(buildAppearanceTab()));
        tabs.addTab("Account", scrollable(buildAccountTab()));
        tabs.addTab("Legal", scrollable(buildLegalTab()));
        tabs.setSelectedIndex(Math.max(0, Math.min(2, initialTab)));

        JPanel closeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        MaterialButton close = MaterialButton.text("Close");
        close.addActionListener(e -> dispose());
        closeRow.add(close);

        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
        add(closeRow, BorderLayout.SOUTH);

        refreshAccountStatus();
        restyle();
        setSize(UiScale.dp(580), UiScale.dp(560));
        UiScale.fitToScreen(this, UiScale.dp(580), UiScale.dp(560), UiScale.dp(420), UiScale.dp(380));
        setLocationRelativeTo(owner);

        MaterialTheme.addChangeListener(themeListener);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                MaterialTheme.removeChangeListener(themeListener);
            }
        });
    }

    /** Wraps a tab's content so it's reachable (via scrolling) even if the dialog is shorter than the content -- e.g. the Account tab with both cards showing. */
    private static JScrollPane scrollable(JPanel content) {
        JScrollPane scroll = new JScrollPane(content);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(UiScale.dp(16));
        return scroll;
    }

    // ---- Appearance tab ----

    private JPanel buildAppearanceTab() {
        JPanel page = new JPanel();
        page.setLayout(new javax.swing.BoxLayout(page, javax.swing.BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(16, 16, 16, 16));

        SurfaceCard themeCard = new SurfaceCard();
        themeCard.setLayout(new GridBagLayout());
        themeCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        cards.add(themeCard);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel themeTitle = new JLabel("Theme");
        themeTitle.setFont(MaterialTheme.FONT_BODY);
        highEmphasisLabels.add(themeTitle);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 8, 0);
        themeCard.add(themeTitle, gc);

        SegmentedControl<MaterialTheme.Mode> themeControl = new SegmentedControl<>(List.of(
                SegmentedControl.Segment.icon(MaterialTheme.Mode.LIGHT, SegmentedControl.SUN, "Light theme"),
                SegmentedControl.Segment.icon(MaterialTheme.Mode.DARK, SegmentedControl.MOON, "Dark theme"),
                SegmentedControl.Segment.icon(MaterialTheme.Mode.SYSTEM, SegmentedControl.MONITOR,
                        "Match system theme")), MaterialTheme.getMode());
        themeControl.setAccessibleName("Theme");
        themeControl.addChangeListener(mode -> {
            MaterialTheme.setMode(mode);
            GuiSettings.saveThemeMode(mode);
        });
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        themeCard.add(themeControl, gc);
        gc.gridy = 2;
        gc.weighty = 1;
        themeCard.add(javax.swing.Box.createGlue(), gc);

        SurfaceCard scaleCard = new SurfaceCard();
        scaleCard.setLayout(new GridBagLayout());
        scaleCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        cards.add(scaleCard);
        GridBagConstraints sc = new GridBagConstraints();
        sc.gridx = 0;
        sc.anchor = GridBagConstraints.WEST;
        sc.fill = GridBagConstraints.HORIZONTAL;

        JLabel scaleTitle = new JLabel("Display scale");
        scaleTitle.setFont(MaterialTheme.FONT_BODY);
        highEmphasisLabels.add(scaleTitle);
        sc.gridy = 0;
        sc.insets = new Insets(0, 0, 8, 0);
        scaleCard.add(scaleTitle, sc);

        JLabel scaleHelp = new JLabel("<html><body style='width: 380px'>Automatic detects a fractional scale "
                + "on Linux (125%, 150%, ...); Windows/macOS are always automatic. "
                + "Applies the next time you open the app.</body></html>");
        scaleHelp.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(scaleHelp);
        sc.gridy = 1;
        sc.insets = new Insets(0, 0, 10, 0);
        scaleCard.add(scaleHelp, sc);

        scaleBox.setEditable(true);
        scaleBox.setSelectedItem(formatScale(GuiSettings.loadScale()));
        scaleBox.addActionListener(e -> onScaleChanged());
        sc.gridy = 2;
        sc.insets = new Insets(0, 0, 6, 0);
        scaleCard.add(scaleBox, sc);

        scaleStatus.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(scaleStatus);
        sc.gridy = 3;
        sc.insets = new Insets(0, 0, 0, 0);
        scaleCard.add(scaleStatus, sc);
        sc.gridy = 4;
        sc.weighty = 1;
        scaleCard.add(javax.swing.Box.createGlue(), sc);

        page.add(themeCard);
        page.add(Box.strut(14));
        page.add(scaleCard);
        page.add(Box.glue());
        return page;
    }

    private static String formatScale(double v) {
        if (v <= 0) {
            return "Automatic";
        }
        return Math.round(v * 100) + "%";
    }

    private void onScaleChanged() {
        Object sel = scaleBox.getEditor().getItem();
        String text = sel == null ? "" : sel.toString().trim();
        if (text.isEmpty() || text.equalsIgnoreCase("automatic") || text.equalsIgnoreCase("auto")) {
            GuiSettings.saveScale(0);
            scaleStatus.setForeground(MaterialTheme.ON_SURFACE_MED);
            scaleStatus.setText("Saved: automatic.");
            return;
        }
        try {
            double v = Double.parseDouble(text.endsWith("%") ? text.substring(0, text.length() - 1) : text);
            if (text.endsWith("%")) {
                v /= 100.0;
            }
            if (v < UiScaleConfig.MIN || v > UiScaleConfig.MAX) {
                scaleStatus.setForeground(MaterialTheme.ERROR);
                scaleStatus.setText(String.format(Locale.ROOT, "Must be between %.0f%% and %.0f%%.",
                        UiScaleConfig.MIN * 100, UiScaleConfig.MAX * 100));
                return;
            }
            GuiSettings.saveScale(v);
            scaleStatus.setForeground(MaterialTheme.ON_SURFACE_MED);
            scaleStatus.setText("Saved: " + formatScale(v) + ".");
        } catch (NumberFormatException ex) {
            scaleStatus.setForeground(MaterialTheme.ERROR);
            scaleStatus.setText("Enter \"Automatic\" or a percentage like 125%.");
        }
    }

    // ---- Account tab ----

    private JPanel buildAccountTab() {
        JPanel page = new JPanel();
        page.setLayout(new javax.swing.BoxLayout(page, javax.swing.BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(16, 16, 16, 16));

        SurfaceCard statusCard = new SurfaceCard();
        statusCard.setLayout(new GridBagLayout());
        statusCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        cards.add(statusCard);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        accountStatus.setFont(MaterialTheme.FONT_BODY);
        highEmphasisLabels.add(accountStatus);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 4, 0);
        statusCard.add(accountStatus, gc);

        accountDetail.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(accountDetail);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 12, 0);
        statusCard.add(accountDetail, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setOpaque(false);
        signInButton.addActionListener(e -> onSignIn());
        signOutButton.addActionListener(e -> onSignOut());
        buttons.add(signInButton);
        buttons.add(signOutButton);
        gc.gridy = 2;
        statusCard.add(buttons, gc);

        SurfaceCard oauthCard = new SurfaceCard();
        oauthCard.setLayout(new GridBagLayout());
        oauthCard.setBorder(new EmptyBorder(16, 18, 16, 18));
        cards.add(oauthCard);
        GridBagConstraints oc = new GridBagConstraints();
        oc.gridx = 0;
        oc.gridwidth = 2;
        oc.anchor = GridBagConstraints.WEST;
        oc.fill = GridBagConstraints.HORIZONTAL;

        JLabel oauthTitle = new JLabel("OAuth app credentials");
        oauthTitle.setFont(MaterialTheme.FONT_BODY);
        highEmphasisLabels.add(oauthTitle);
        oc.gridy = 0;
        oc.insets = new Insets(0, 0, 4, 0);
        oauthCard.add(oauthTitle, oc);

        JLabel oauthHelp = new JLabel("<html><body style='width: 380px'>Needed once before signing in with a "
                + "provider. Same keys as <code>todo config set</code> -- see docs/oauth-setup.md.</body></html>");
        oauthHelp.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(oauthHelp);
        oc.gridy = 1;
        oc.insets = new Insets(0, 0, 14, 0);
        oauthCard.add(oauthHelp, oc);

        Settings settings = Settings.load();
        googleClientId.setText(settings.get(OAuthProvider.GOOGLE.clientIdConfigKey()).orElse(""));
        googleClientSecret.setText(settings.get(OAuthProvider.GOOGLE.clientSecretConfigKey()).orElse(""));
        githubClientId.setText(settings.get(OAuthProvider.GITHUB.clientIdConfigKey()).orElse(""));

        oc.gridwidth = 1;
        addFieldRow(oauthCard, oc, 2, "Google client ID", googleClientId);
        addFieldRow(oauthCard, oc, 3, "Google client secret", googleClientSecret);
        addFieldRow(oauthCard, oc, 4, "GitHub client ID", githubClientId);

        oauthSaveStatus.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(oauthSaveStatus);
        oc.gridx = 0;
        oc.gridy = 5;
        oc.gridwidth = 2;
        oc.insets = new Insets(10, 0, 6, 0);
        oauthCard.add(oauthSaveStatus, oc);

        MaterialButton saveOauth = MaterialButton.contained("Save");
        saveOauth.addActionListener(e -> onSaveOAuthConfig());
        oc.gridy = 6;
        oauthCard.add(saveOauth, oc);

        page.add(statusCard);
        page.add(Box.strut(14));
        page.add(oauthCard);
        page.add(Box.glue());
        return page;
    }

    private void addFieldRow(JPanel parent, GridBagConstraints gc, int row, String label, RoundedTextField field) {
        JLabel l = new JLabel(label);
        l.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(l);
        gc.gridx = 0;
        gc.gridy = row;
        gc.weightx = 0;
        gc.insets = new Insets(0, 0, 8, 10);
        parent.add(l, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        parent.add(field, gc);
    }

    private void onSaveOAuthConfig() {
        try {
            Settings settings = Settings.load();
            setOrUnset(settings, OAuthProvider.GOOGLE.clientIdConfigKey(), googleClientId.getText());
            setOrUnset(settings, OAuthProvider.GOOGLE.clientSecretConfigKey(), googleClientSecret.getText());
            setOrUnset(settings, OAuthProvider.GITHUB.clientIdConfigKey(), githubClientId.getText());
            oauthSaveStatus.setForeground(MaterialTheme.ON_SURFACE_MED);
            oauthSaveStatus.setText("Saved.");
        } catch (IOException ex) {
            oauthSaveStatus.setForeground(MaterialTheme.ERROR);
            oauthSaveStatus.setText("Could not save: " + ex.getMessage());
        }
    }

    private static void setOrUnset(Settings settings, String key, String value) throws IOException {
        String v = value == null ? "" : value.trim();
        if (v.isEmpty()) {
            settings.unset(key);
        } else {
            settings.set(key, v);
        }
    }

    private void onSignIn() {
        Optional<OAuthProvider.Identity> identity = LoginDialog.show((JFrame) getOwner());
        if (identity.isPresent()) {
            refreshAccountStatus();
            if (onAccountChanged != null) {
                onAccountChanged.run();
            }
        }
    }

    private void onSignOut() {
        Optional<OAuthProvider.Identity> current = AuthSession.current();
        if (current.isEmpty()) {
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "Sign out of " + AuthSession.describe(current.get()) + "?\n"
                        + "Your tasks for this identity stay on disk; you'll see the default list again.",
                "Sign out", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            AuthSession.logout();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this, "Could not sign out: " + ex.getMessage(),
                    "Sign out failed", JOptionPane.ERROR_MESSAGE);
            return;
        }
        refreshAccountStatus();
        if (onAccountChanged != null) {
            onAccountChanged.run();
        }
    }

    private void refreshAccountStatus() {
        Optional<OAuthProvider.Identity> identity = AuthSession.current();
        if (identity.isPresent()) {
            accountStatus.setText("Signed in as " + AuthSession.describe(identity.get()));
            accountDetail.setText("Tasks stored at " + AuthSession.taskFileFor(identity.get()));
            signInButton.setVisible(false);
            signOutButton.setVisible(true);
        } else {
            accountStatus.setText("Not signed in");
            accountDetail.setText("Tasks stored at " + TaskStorage.defaultLocation());
            signInButton.setVisible(true);
            signOutButton.setVisible(false);
        }
    }

    // ---- Legal tab ----

    private JPanel buildLegalTab() {
        JPanel page = new JPanel();
        page.setLayout(new javax.swing.BoxLayout(page, javax.swing.BoxLayout.Y_AXIS));
        page.setBorder(new EmptyBorder(16, 16, 16, 16));

        SurfaceCard card = new SurfaceCard();
        card.setLayout(new GridBagLayout());
        card.setBorder(new EmptyBorder(16, 18, 16, 18));
        cards.add(card);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.anchor = GridBagConstraints.WEST;
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Privacy & terms");
        title.setFont(MaterialTheme.FONT_BODY);
        highEmphasisLabels.add(title);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 4, 0);
        card.add(title, gc);

        JLabel help = new JLabel("<html><body style='width: 380px'>The exact text "
                + "<code>todo privacy</code> / <code>todo terms</code> print.</body></html>");
        help.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(help);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 14, 0);
        card.add(help, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setOpaque(false);
        MaterialButton privacy = MaterialButton.contained("View privacy policy");
        privacy.addActionListener(e -> showLegalText("Privacy", LegalText.PRIVACY));
        MaterialButton terms = MaterialButton.contained("View terms");
        terms.addActionListener(e -> showLegalText("Terms", LegalText.TERMS));
        buttons.add(privacy);
        buttons.add(terms);
        gc.gridy = 2;
        card.add(buttons, gc);
        gc.gridy = 3;
        gc.weighty = 1;
        card.add(javax.swing.Box.createGlue(), gc);

        page.add(card);
        page.add(Box.glue());
        return page;
    }

    private void showLegalText(String title, String text) {
        JDialog dialog = new JDialog(this, title, true);
        JTextArea area = new JTextArea(text);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(UiScale.font(new Font(Font.MONOSPACED, Font.PLAIN, 13)));
        area.setBorder(new EmptyBorder(14, 16, 14, 16));
        area.setBackground(MaterialTheme.SURFACE);
        area.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        area.setCaretPosition(0);
        JScrollPane scroll = new JScrollPane(area);
        scroll.getViewport().setBackground(MaterialTheme.SURFACE);

        JPanel closeRow = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 6));
        closeRow.setBackground(MaterialTheme.SURFACE);
        MaterialButton close = MaterialButton.text("Close");
        close.addActionListener(e -> dialog.dispose());
        closeRow.add(close);

        dialog.setLayout(new BorderLayout());
        dialog.add(scroll, BorderLayout.CENTER);
        dialog.add(closeRow, BorderLayout.SOUTH);
        dialog.getContentPane().setBackground(MaterialTheme.SURFACE);
        UiScale.fitToScreen(dialog, UiScale.dp(520), UiScale.dp(480), UiScale.dp(360), UiScale.dp(300));
        dialog.setLocationRelativeTo(this);
        dialog.setVisible(true);
    }

    // ---- shared ----

    private void restyle() {
        getContentPane().setBackground(MaterialTheme.BACKGROUND);
        tabs.setBackground(MaterialTheme.BACKGROUND);
        tabs.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        googleClientId.restyle();
        googleClientSecret.restyle();
        githubClientId.restyle();
        for (JLabel l : highEmphasisLabels) {
            l.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        }
        for (JLabel l : medEmphasisLabels) {
            l.setForeground(MaterialTheme.ON_SURFACE_MED);
        }
        for (int i = 0; i < tabs.getTabCount(); i++) {
            java.awt.Component comp = tabs.getComponentAt(i);
            comp.setBackground(MaterialTheme.BACKGROUND);
            if (comp instanceof JScrollPane scroll) {
                scroll.getViewport().setBackground(MaterialTheme.BACKGROUND);
                scroll.getViewport().getView().setBackground(MaterialTheme.BACKGROUND);
            }
        }
    }

    /** Tiny vertical-spacing helpers so the three tab builders above read cleanly. */
    private static final class Box {
        static java.awt.Component strut(int px) {
            return javax.swing.Box.createVerticalStrut(UiScale.dp(px));
        }

        static java.awt.Component glue() {
            return javax.swing.Box.createVerticalGlue();
        }
    }
}

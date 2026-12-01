import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;

/**
 * The GUI's {@code todo auth login <google|github>}: pick a provider,
 * fill in its OAuth app credentials the first time (the exact same
 * {@code todo config} keys {@link AuthSession#login} itself reads, via
 * {@link OAuthProvider#clientIdConfigKey()}), then run the same RFC 8628
 * device flow end to end -- a user code to enter at a verification URL,
 * polled until approved -- just driving dialog state instead of a
 * terminal, and finishing through the identical {@link AuthSession#save}
 * step the CLI path uses.
 *
 * <p>Signing in is optional here exactly like on the CLI: closing the
 * dialog without finishing leaves the app in its normal, anonymous
 * default state. See {@link LegalText#PRIVACY} for what signing in does
 * and doesn't do.
 */
public final class LoginDialog extends JDialog {
    private static final String CARD_PICK = "pick";
    private static final String CARD_CREDENTIALS = "credentials";
    private static final String CARD_WAITING = "waiting";
    private static final String CARD_ERROR = "error";

    private final CardLayout cards = new CardLayout();
    private final JPanel body = new JPanel(cards);
    private final Runnable themeListener = this::restyle;

    private OAuthProvider.Identity result;
    private Worker activeWorker;
    private OAuthProvider pendingProvider;

    // Labels colored from MaterialTheme, reapplied by restyle() on every theme change.
    private final List<JLabel> highEmphasisLabels = new ArrayList<>();
    private final List<JLabel> medEmphasisLabels = new ArrayList<>();

    // "missing credentials" card
    private final JLabel credTitle = new JLabel();
    private final JLabel credHelp = new JLabel();
    private final RoundedTextField clientIdField = RoundedTextField.field(20, "Client ID");
    private final RoundedTextField clientSecretField = RoundedTextField.field(20, "Client secret");
    private final JLabel clientSecretRowLabel = new JLabel("Client secret");
    private final JLabel credError = new JLabel(" ");

    // "waiting for approval" card
    private final JLabel waitTitle = new JLabel("Waiting for approval…");
    private final JLabel codeValue = new JLabel("……");
    private final JLabel uriValue = new JLabel(" ");
    private final JButton copyButton = new JButton("Copy code");
    private final JButton openButton = new JButton("Open in browser");

    // "error" card
    private final JLabel errorLabel = new JLabel();

    public LoginDialog(JFrame owner) {
        super(owner, "Sign in", true);
        setResizable(false);

        body.setBorder(new EmptyBorder(24, 28, 18, 28));
        body.add(buildPickCard(), CARD_PICK);
        body.add(buildCredentialsCard(), CARD_CREDENTIALS);
        body.add(buildWaitingCard(), CARD_WAITING);
        body.add(buildErrorCard(), CARD_ERROR);

        setLayout(new BorderLayout());
        add(body, BorderLayout.CENTER);
        restyle();
        showCard(CARD_PICK);
        setLocationRelativeTo(owner);

        MaterialTheme.addChangeListener(themeListener);
        addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                MaterialTheme.removeChangeListener(themeListener);
                cancelActiveWorker();
            }
        });
    }

    /** Shows the dialog modally and returns the identity signed in, or empty if the person closed it without finishing. */
    public static Optional<OAuthProvider.Identity> show(JFrame owner) {
        LoginDialog dialog = new LoginDialog(owner);
        dialog.setVisible(true);
        return Optional.ofNullable(dialog.result);
    }

    // ---- "pick a provider" card ----

    private JPanel buildPickCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 14, 0);
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Sign in");
        title.setFont(MaterialTheme.FONT_TITLE);
        highEmphasisLabels.add(title);
        gc.gridy = 0;
        card.add(title, gc);

        JLabel subtitle = new JLabel("<html><body style='width: 320px'>Optional, same as "
                + "<code>todo auth login</code>. Tells this device's tasks apart on a shared machine -- "
                + "nothing is uploaded. See Privacy in Settings.</body></html>");
        subtitle.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(subtitle);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 20, 0);
        card.add(subtitle, gc);

        MaterialButton google = MaterialButton.contained("Continue with Google");
        google.setPreferredSize(new Dimension(UiScale.dp(260), google.getPreferredSize().height));
        google.addActionListener(e -> onChooseProvider(OAuthProvider.GOOGLE));
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 10, 0);
        card.add(google, gc);

        MaterialButton github = MaterialButton.contained("Continue with GitHub");
        github.setPreferredSize(new Dimension(UiScale.dp(260), github.getPreferredSize().height));
        github.addActionListener(e -> onChooseProvider(OAuthProvider.GITHUB));
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 16, 0);
        card.add(github, gc);

        MaterialButton cancel = MaterialButton.text("Not now");
        cancel.addActionListener(e -> dispose());
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 0, 0);
        card.add(cancel, gc);

        return card;
    }

    private void onChooseProvider(OAuthProvider provider) {
        pendingProvider = provider;
        Settings settings = Settings.load();
        String clientId = settings.get(provider.clientIdConfigKey()).orElse("");
        String clientSecret = provider.needsClientSecret()
                ? settings.get(provider.clientSecretConfigKey()).orElse("") : "";
        if (clientId.isBlank() || (provider.needsClientSecret() && clientSecret.isBlank())) {
            clientIdField.setText(clientId);
            clientSecretField.setText(clientSecret);
            clientSecretRowLabel.setVisible(provider.needsClientSecret());
            clientSecretField.setVisible(provider.needsClientSecret());
            credTitle.setText(provider.displayName() + " OAuth app");
            credHelp.setText("<html><body style='width: 320px'>No " + provider.displayName()
                    + " client ID is configured yet. See docs/oauth-setup.md -- it's free and takes a "
                    + "couple of minutes. This is saved the same place <code>todo config set</code> "
                    + "saves it.</body></html>");
            credError.setText(" ");
            showCard(CARD_CREDENTIALS);
        } else {
            startLogin(provider, clientId, clientSecret);
        }
    }

    // ---- "missing credentials" card ----

    private JPanel buildCredentialsCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.gridwidth = 2;
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;

        credTitle.setFont(MaterialTheme.FONT_TITLE);
        highEmphasisLabels.add(credTitle);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 10, 0);
        card.add(credTitle, gc);

        credHelp.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(credHelp);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 18, 0);
        card.add(credHelp, gc);

        gc.gridwidth = 1;
        JLabel idLabel = new JLabel("Client ID");
        idLabel.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(idLabel);
        gc.gridx = 0;
        gc.gridy = 2;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        gc.insets = new Insets(0, 0, 10, 10);
        card.add(idLabel, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        card.add(clientIdField, gc);

        clientSecretRowLabel.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(clientSecretRowLabel);
        gc.gridx = 0;
        gc.gridy = 3;
        gc.weightx = 0;
        gc.fill = GridBagConstraints.NONE;
        card.add(clientSecretRowLabel, gc);
        gc.gridx = 1;
        gc.weightx = 1;
        gc.fill = GridBagConstraints.HORIZONTAL;
        card.add(clientSecretField, gc);

        credError.setFont(MaterialTheme.FONT_CAPTION);
        credError.setForeground(MaterialTheme.ERROR);
        gc.gridx = 0;
        gc.gridy = 4;
        gc.gridwidth = 2;
        gc.insets = new Insets(10, 0, 4, 0);
        card.add(credError, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        buttons.setOpaque(false);
        MaterialButton back = MaterialButton.text("Back");
        back.addActionListener(e -> showCard(CARD_PICK));
        MaterialButton save = MaterialButton.contained("Save & continue");
        save.addActionListener(e -> onSaveCredentials());
        buttons.add(back);
        buttons.add(save);
        gc.gridy = 5;
        gc.insets = new Insets(14, 0, 0, 0);
        card.add(buttons, gc);

        return card;
    }

    private void onSaveCredentials() {
        String clientId = clientIdField.getText() == null ? "" : clientIdField.getText().trim();
        String clientSecret = clientSecretField.getText() == null ? "" : clientSecretField.getText().trim();
        if (clientId.isBlank()) {
            credError.setText("Client ID can't be empty.");
            return;
        }
        if (pendingProvider.needsClientSecret() && clientSecret.isBlank()) {
            credError.setText("Client secret can't be empty.");
            return;
        }
        try {
            Settings settings = Settings.load();
            settings.set(pendingProvider.clientIdConfigKey(), clientId);
            if (pendingProvider.needsClientSecret()) {
                settings.set(pendingProvider.clientSecretConfigKey(), clientSecret);
            }
        } catch (IOException ex) {
            credError.setText("Could not save: " + ex.getMessage());
            return;
        }
        startLogin(pendingProvider, clientId, clientSecret);
    }

    // ---- "waiting for approval" card ----

    private JPanel buildWaitingCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;

        waitTitle.setFont(MaterialTheme.FONT_TITLE);
        highEmphasisLabels.add(waitTitle);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 18, 0);
        card.add(waitTitle, gc);

        JLabel codeCaption = new JLabel("Enter this code:");
        codeCaption.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(codeCaption);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 4, 0);
        card.add(codeCaption, gc);

        codeValue.setFont(UiScale.font(new Font(Font.MONOSPACED, Font.BOLD, 28)));
        highEmphasisLabels.add(codeValue);
        gc.gridy = 2;
        gc.insets = new Insets(0, 0, 14, 0);
        card.add(codeValue, gc);

        JLabel uriCaption = new JLabel("At:");
        uriCaption.setFont(MaterialTheme.FONT_CAPTION);
        medEmphasisLabels.add(uriCaption);
        gc.gridy = 3;
        gc.insets = new Insets(0, 0, 4, 0);
        card.add(uriCaption, gc);

        uriValue.setFont(MaterialTheme.FONT_BODY);
        highEmphasisLabels.add(uriValue);
        gc.gridy = 4;
        gc.insets = new Insets(0, 0, 18, 0);
        card.add(uriValue, gc);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        actions.setOpaque(false);
        copyButton.addActionListener(e -> copyCode());
        openButton.addActionListener(e -> openInBrowser());
        copyButton.setEnabled(false);
        openButton.setEnabled(false);
        actions.add(openButton);
        actions.add(copyButton);
        gc.gridy = 5;
        gc.insets = new Insets(0, 0, 10, 0);
        card.add(actions, gc);

        MaterialButton cancel = MaterialButton.text("Cancel");
        cancel.addActionListener(e -> {
            cancelActiveWorker();
            showCard(CARD_PICK);
        });
        gc.gridy = 6;
        gc.insets = new Insets(10, 0, 0, 0);
        card.add(cancel, gc);

        return card;
    }

    private void copyCode() {
        String text = codeValue.getText();
        if (text != null && !text.isBlank()) {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new StringSelection(text.trim()), null);
        }
    }

    private void openInBrowser() {
        String uri = uriValue.getText();
        if (uri == null || uri.isBlank()) {
            return;
        }
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(uri.trim()));
            }
        } catch (Exception ignored) {
            // The person can still copy the URL/code by hand; this is a convenience, not a requirement.
        }
    }

    private void startLogin(OAuthProvider provider, String clientId, String clientSecret) {
        waitTitle.setText("Requesting a login code…");
        codeValue.setText("……");
        uriValue.setText(" ");
        copyButton.setEnabled(false);
        openButton.setEnabled(false);
        showCard(CARD_WAITING);

        activeWorker = new Worker(provider, clientId, clientSecret);
        activeWorker.execute();
    }

    private void cancelActiveWorker() {
        if (activeWorker != null && !activeWorker.isDone()) {
            activeWorker.cancel(true);
        }
    }

    /** Runs the three device-flow steps off the EDT, same division of labor as {@link AuthSession#login}. */
    private final class Worker extends SwingWorker<OAuthProvider.Identity, OAuthProvider.DeviceCode> {
        private final OAuthProvider provider;
        private final String clientId;
        private final String clientSecret;

        Worker(OAuthProvider provider, String clientId, String clientSecret) {
            this.provider = provider;
            this.clientId = clientId;
            this.clientSecret = clientSecret;
        }

        @Override
        protected OAuthProvider.Identity doInBackground() throws Exception {
            OAuthProvider.DeviceCode code = provider.requestDeviceCode(clientId);
            publish(code);
            String token = provider.pollForToken(clientId, clientSecret, code);
            return provider.fetchIdentity(token);
        }

        @Override
        protected void process(List<OAuthProvider.DeviceCode> chunks) {
            OAuthProvider.DeviceCode code = chunks.get(chunks.size() - 1);
            waitTitle.setText("Waiting for approval…");
            codeValue.setText(code.userCode());
            uriValue.setText(code.verificationUri());
            copyButton.setEnabled(true);
            openButton.setEnabled(true);
        }

        @Override
        protected void done() {
            if (isCancelled()) {
                return; // the person clicked Cancel; already back on the pick card
            }
            try {
                OAuthProvider.Identity identity = get();
                AuthSession.save(identity);
                result = identity;
                dispose();
            } catch (CancellationException ce) {
                // same as isCancelled() above; nothing further to show
            } catch (ExecutionException ee) {
                Throwable cause = ee.getCause();
                errorLabel.setText(cause != null && cause.getMessage() != null
                        ? cause.getMessage() : "Sign-in failed.");
                showCard(CARD_ERROR);
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
            } catch (IOException ioe) {
                errorLabel.setText("Could not save the signed-in session: " + ioe.getMessage());
                showCard(CARD_ERROR);
            }
        }
    }

    // ---- "error" card ----

    private JPanel buildErrorCard() {
        JPanel card = new JPanel(new GridBagLayout());
        card.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.fill = GridBagConstraints.HORIZONTAL;

        JLabel title = new JLabel("Sign-in failed");
        title.setFont(MaterialTheme.FONT_TITLE);
        highEmphasisLabels.add(title);
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 12, 0);
        card.add(title, gc);

        errorLabel.setFont(MaterialTheme.FONT_BODY);
        gc.gridy = 1;
        gc.insets = new Insets(0, 0, 20, 0);
        card.add(errorLabel, gc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        buttons.setOpaque(false);
        MaterialButton tryAgain = MaterialButton.contained("Try again");
        tryAgain.addActionListener(e -> showCard(CARD_PICK));
        MaterialButton close = MaterialButton.text("Close");
        close.addActionListener(e -> dispose());
        buttons.add(tryAgain);
        buttons.add(close);
        gc.gridy = 2;
        card.add(buttons, gc);

        return card;
    }

    // ---- shared ----

    private void showCard(String name) {
        cards.show(body, name);
        pack();
        if (getOwner() != null) {
            setLocationRelativeTo(getOwner());
        }
    }

    private void restyle() {
        getContentPane().setBackground(MaterialTheme.SURFACE);
        body.setBackground(MaterialTheme.SURFACE);
        clientIdField.restyle();
        clientSecretField.restyle();
        for (JLabel l : highEmphasisLabels) {
            l.setForeground(MaterialTheme.ON_SURFACE_HIGH);
        }
        for (JLabel l : medEmphasisLabels) {
            l.setForeground(MaterialTheme.ON_SURFACE_MED);
        }
        errorLabel.setForeground(MaterialTheme.ERROR);
        credError.setForeground(MaterialTheme.ERROR);
    }
}

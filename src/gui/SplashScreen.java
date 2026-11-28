import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GradientPaint;
import java.awt.RenderingHints;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * A brief, simple splash screen shown while the app starts up: an
 * undecorated window with the app name on a Material primary-color
 * gradient, and a thin indeterminate progress bar. Purely cosmetic —
 * real startup work (loading the task file) happens underneath it — but
 * it gives the GUI a moment of visible branding instead of popping the
 * main window up instantly.
 */
public final class SplashScreen {

    private static final int WIDTH = 420;
    private static final int HEIGHT = 240;
    private static final int MIN_VISIBLE_MS = 900;

    private SplashScreen() {}

    /** Shows the splash, then invokes {@code onFinished} on the EDT once it's done. */
    public static void showThen(Runnable onFinished) {
        JWindow window = new JWindow();
        window.setSize(WIDTH, HEIGHT);
        window.setLocationRelativeTo(null); // center on screen
        window.getContentPane().add(buildContent());
        window.setVisible(true);

        Timer timer = new Timer(MIN_VISIBLE_MS, e -> {
            window.dispose();
            onFinished.run();
        });
        timer.setRepeats(false);
        timer.start();
    }

    private static JPanel buildContent() {
        JPanel panel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, MaterialTheme.PRIMARY, 0, getHeight(), MaterialTheme.PRIMARY_VARIANT));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        panel.setOpaque(false);
        panel.setPreferredSize(new Dimension(WIDTH, HEIGHT));
        panel.setBorder(new EmptyBorder(0, 0, 0, 0));

        JLabel title = new JLabel("To-Do", SwingConstants.CENTER);
        title.setForeground(MaterialTheme.ON_PRIMARY);
        title.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 40));

        JLabel subtitle = new JLabel("CLI To-Do List", SwingConstants.CENTER);
        subtitle.setForeground(new Color(255, 255, 255, 200));
        subtitle.setFont(MaterialTheme.FONT_BODY);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new javax.swing.BoxLayout(center, javax.swing.BoxLayout.Y_AXIS));
        title.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        subtitle.setAlignmentX(java.awt.Component.CENTER_ALIGNMENT);
        center.add(javax.swing.Box.createVerticalGlue());
        center.add(title);
        center.add(javax.swing.Box.createVerticalStrut(6));
        center.add(subtitle);
        center.add(javax.swing.Box.createVerticalGlue());

        JProgressBar bar = new JProgressBar();
        bar.setIndeterminate(true);
        bar.setBorderPainted(false);
        bar.setForeground(MaterialTheme.SECONDARY);
        bar.setBackground(MaterialTheme.PRIMARY_VARIANT);
        bar.setPreferredSize(new Dimension(WIDTH, 4));

        panel.add(center, BorderLayout.CENTER);
        panel.add(bar, BorderLayout.SOUTH);
        return panel;
    }
}

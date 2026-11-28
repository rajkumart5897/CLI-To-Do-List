import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;

/**
 * A slim, arrow-less scroll bar with a rounded thumb that brightens on
 * hover, colored from {@link MaterialTheme} at paint time. Replaces
 * Nimbus's chunky gradient scroll bar, which doesn't suit either theme.
 * The UI is re-installed from {@link #updateUI()} so a look-and-feel
 * rebuild (a theme switch) doesn't swap it back out.
 */
public final class ThinScrollBar extends JScrollBar {
    public ThinScrollBar(int orientation) {
        super(orientation);
        setOpaque(false);
    }

    @Override
    public void updateUI() {
        setUI(new ThinUI());
        setPreferredSize(null);
    }

    @Override
    public Dimension getPreferredSize() {
        return getOrientation() == VERTICAL ? new Dimension(12, 40) : new Dimension(40, 12);
    }

    private static final class ThinUI extends BasicScrollBarUI {
        @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
        @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }

        private static JButton zeroButton() {
            JButton b = new JButton();
            b.setPreferredSize(new Dimension(0, 0));
            b.setMinimumSize(new Dimension(0, 0));
            b.setMaximumSize(new Dimension(0, 0));
            b.setFocusable(false);
            return b;
        }

        @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) { /* transparent */ }

        @Override
        protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
            if (r.isEmpty() || !scrollbar.isEnabled()) return;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color base = MaterialTheme.ON_SURFACE_MED;
            int alpha = isDragging ? 150 : isThumbRollover() ? 120 : 70;
            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha));
            boolean vertical = scrollbar.getOrientation() == VERTICAL;
            int inset = 3;
            if (vertical) {
                g2.fillRoundRect(r.x + inset, r.y + 1, r.width - inset * 2, r.height - 2, r.width - inset * 2, r.width - inset * 2);
            } else {
                g2.fillRoundRect(r.x + 1, r.y + inset, r.width - 2, r.height - inset * 2, r.height - inset * 2, r.height - inset * 2);
            }
            g2.dispose();
        }
    }
}

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JPanel;

/**
 * The rounded, softly-elevated surface the task table (and the account and
 * settings sections) sit in: a shadow, a surface-coloured fill, children
 * clipped to the rounded shape, and a one-device-pixel outline drawn last
 * so the clipped children can't cover it. Colors are read from
 * {@link MaterialTheme} at paint time, so it follows light/dark switches
 * with no wiring, and its geometry follows the display scale.
 */
public class SurfaceCard extends JPanel {
    private static final int ARC = 16;

    public SurfaceCard() {
        setOpaque(false);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = UiScale.dpGraphics(g);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = UiScale.dpWidth(this);
        int h = UiScale.dpHeight(this);
        MaterialTheme.paintElevation(g2, 0, 0, w, h - 1, ARC, 2);
        g2.setColor(MaterialTheme.SURFACE);
        g2.fillRoundRect(0, 0, w, h, ARC, ARC);
        g2.dispose();
        super.paintComponent(g);
    }

    /** Clips the children to the rounded shape so their corners aren't square. */
    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int arc = UiScale.dp(ARC);
        g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
        super.paintChildren(g2);
        g2.dispose();
    }

    /** The outline goes on last so the clipped children can't cover it. */
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = UiScale.dpGraphics(g);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        g2.setColor(MaterialTheme.DIVIDER);
        // One device pixel wide at any scale (a fixed 1-unit stroke is 1.25px at 125%,
        // which renders uneven and soft).
        double px = UiScale.pixel(g2);
        double w = getWidth() / UiScale.factor();
        double h = getHeight() / UiScale.factor();
        g2.setStroke(new java.awt.BasicStroke((float) px));
        g2.draw(new RoundRectangle2D.Double(px / 2, px / 2, w - px, h - px, ARC, ARC));
        g2.dispose();
    }
}

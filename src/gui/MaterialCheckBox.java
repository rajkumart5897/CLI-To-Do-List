import javax.swing.JCheckBox;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/**
 * A Material-style checkbox (rounded square, filled with the primary
 * color and a white tick when checked), painted by hand from
 * {@link MaterialTheme} colors so it matches in light and dark and isn't
 * subject to Nimbus's gradient bevels. It still extends {@link JCheckBox},
 * so keyboard handling, accessibility and table-cell editing work as usual.
 * With no text it centers the box (table cells); with text it draws the
 * label to the right.
 */
public final class MaterialCheckBox extends JCheckBox {
    private static final int BOX = 18;
    private static final int GAP = 10;

    /** Where the box is used, which decides how it paints its background. */
    private enum Kind {
        /** A labelled box in a form: plain background. */
        STANDALONE,
        /** The done column's renderer: row background plus the row's hairline divider. */
        CELL,
        /** The done column's editor: always on a selected row, so the selection tint. */
        CELL_EDITOR
    }

    private final Kind kind;

    private MaterialCheckBox(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setOpaque(true);
        setFont(MaterialTheme.FONT_BODY);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setHorizontalAlignment(CENTER);
    }

    /** A labelled checkbox for forms. */
    public static MaterialCheckBox labelled(String text) {
        return new MaterialCheckBox(text, Kind.STANDALONE);
    }

    /** A bare box for the done column's renderer. */
    public static MaterialCheckBox forTableCell() {
        return new MaterialCheckBox(null, Kind.CELL);
    }

    /** A bare box for the done column's in-place editor. */
    public static MaterialCheckBox forTableEditor() {
        return new MaterialCheckBox(null, Kind.CELL_EDITOR);
    }

    @Override
    public Dimension getPreferredSize() {
        String t = getText();
        if (t == null || t.isEmpty()) return new Dimension(BOX + 14, BOX + 8);
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(BOX + GAP + fm.stringWidth(t) + 4, Math.max(BOX + 8, fm.getHeight() + 6));
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth();
        int h = getHeight();

        if (isOpaque()) {
            g2.setColor(kind == Kind.CELL_EDITOR ? MaterialTheme.SELECTION_TINT : getBackground());
            g2.fillRect(0, 0, w, h);
        }
        if (kind != Kind.STANDALONE) {
            g2.setColor(MaterialTheme.DIVIDER); // continue the row's hairline under this cell
            g2.fillRect(0, h - 1, w, 1);
        }

        String text = getText();
        boolean hasText = text != null && !text.isEmpty();
        int bx = hasText ? 2 : (w - BOX) / 2;
        int by = (h - BOX) / 2 - (kind == Kind.STANDALONE ? 0 : 1);

        if (getModel().isPressed() || getModel().isRollover()) {
            Color base = MaterialTheme.PRIMARY;
            g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(), getModel().isPressed() ? 50 : 28));
            g2.fillOval(bx - 7, by - 7, BOX + 14, BOX + 14);
        }

        if (isSelected()) {
            g2.setColor(MaterialTheme.PRIMARY);
            g2.fill(new RoundRectangle2D.Float(bx, by, BOX, BOX, 6, 6));
            g2.setColor(MaterialTheme.ON_PRIMARY);
            g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D tick = new Path2D.Float();
            tick.moveTo(bx + 4.6, by + 9.4);
            tick.lineTo(bx + 7.7, by + 12.4);
            tick.lineTo(bx + 13.4, by + 5.8);
            g2.draw(tick);
        } else {
            g2.setColor(MaterialTheme.ON_SURFACE_MED);
            g2.setStroke(new BasicStroke(1.8f));
            g2.draw(new RoundRectangle2D.Float(bx + 0.9f, by + 0.9f, BOX - 1.8f, BOX - 1.8f, 5, 5));
        }

        if (isFocusOwner()) {
            g2.setColor(MaterialTheme.PRIMARY);
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(bx - 2.5f, by - 2.5f, BOX + 5, BOX + 5, 9, 9));
        }

        if (hasText) {
            g2.setFont(getFont());
            g2.setColor(isEnabled() ? MaterialTheme.ON_SURFACE_HIGH : MaterialTheme.ON_SURFACE_DISABLED);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(text, bx + BOX + GAP, (h + fm.getAscent() - fm.getDescent()) / 2);
        }
        g2.dispose();
    }
}

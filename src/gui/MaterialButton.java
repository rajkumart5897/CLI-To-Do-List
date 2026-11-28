import javax.swing.JButton;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A small set of Material Design 2 button styles: flat uppercase
 * {@code TEXT} buttons, filled {@code CONTAINED} buttons, and a circular
 * elevated {@code FAB} (floating action button) with a hand-drawn plus
 * glyph. Each approximates the real Material elevation/ripple behavior
 * (shadow that deepens on press, a light hover/press tint) using plain
 * Graphics2D painting, so no icon files or extra libraries are needed.
 */
public final class MaterialButton extends JButton {
    public enum Variant { TEXT, CONTAINED, FAB }

    private final Variant variant;
    private final Color baseColor;
    private final Color fgColor;

    public MaterialButton(String text, Variant variant, Color baseColor, Color fgColor) {
        super(text);
        this.variant = variant;
        this.baseColor = baseColor;
        this.fgColor = fgColor;
        setForeground(fgColor);
        setFont(MaterialTheme.FONT_BUTTON);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (variant == Variant.FAB) {
            setText(null);
            setPreferredSize(new Dimension(52, 52));
            setToolTipText(text);
        } else {
            setText(text == null ? null : text.toUpperCase());
            setBorder(new EmptyBorder(9, 18, 9, 18));
        }
    }

    public static MaterialButton text(String label) {
        return new MaterialButton(label, Variant.TEXT, MaterialTheme.PRIMARY, MaterialTheme.PRIMARY);
    }

    public static MaterialButton contained(String label) {
        return new MaterialButton(label, Variant.CONTAINED, MaterialTheme.PRIMARY, MaterialTheme.ON_PRIMARY);
    }

    public static MaterialButton danger(String label) {
        return new MaterialButton(label, Variant.TEXT, MaterialTheme.ERROR, MaterialTheme.ERROR);
    }

    public static MaterialButton fab(String tooltip) {
        return new MaterialButton(tooltip, Variant.FAB, MaterialTheme.SECONDARY, MaterialTheme.ON_SECONDARY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        boolean pressed = getModel().isPressed();
        boolean hover = getModel().isRollover();

        switch (variant) {
            case FAB -> {
                int dp = pressed ? 10 : hover ? 8 : 6;
                MaterialTheme.paintElevation(g2, 2, 2, w - 4, h - 4, w - 4, dp);
                g2.setColor(shade(baseColor, pressed, hover));
                g2.fillOval(2, 2, w - 4, h - 4);
                g2.setColor(fgColor);
                g2.setStroke(new java.awt.BasicStroke(2.4f));
                int cx = w / 2, cy = h / 2, r = Math.min(w, h) / 5;
                g2.drawLine(cx - r, cy, cx + r, cy);
                g2.drawLine(cx, cy - r, cx, cy + r);
            }
            case CONTAINED -> {
                int dp = pressed ? 1 : hover ? 4 : 2;
                MaterialTheme.paintElevation(g2, 0, 0, w, h - 2, 6, dp);
                g2.setColor(shade(baseColor, pressed, hover));
                g2.fillRoundRect(0, 0, w, h - 2, 6, 6);
            }
            case TEXT -> {
                if (pressed || hover) {
                    g2.setColor(new Color(baseColor.getRed(), baseColor.getGreen(), baseColor.getBlue(),
                            pressed ? 36 : 18));
                    g2.fillRoundRect(0, 0, w, h, 6, 6);
                }
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private static Color shade(Color c, boolean pressed, boolean hover) {
        if (pressed) return c.darker();
        if (hover) return brighten(c, 0.08f);
        return c;
    }

    private static Color brighten(Color c, float amount) {
        int r = Math.min(255, Math.round(c.getRed() + (255 - c.getRed()) * amount));
        int g = Math.min(255, Math.round(c.getGreen() + (255 - c.getGreen()) * amount));
        int b = Math.min(255, Math.round(c.getBlue() + (255 - c.getBlue()) * amount));
        return new Color(r, g, b);
    }
}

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
 *
 * <p>A button stores a {@link Role}, not a color: the actual colors are
 * looked up from {@link MaterialTheme} each time it paints, so buttons
 * follow light/dark switches automatically.
 */
public final class MaterialButton extends JButton {
    public enum Variant { TEXT, CONTAINED, FAB }

    /** Which theme color the button is built from. */
    public enum Role { PRIMARY, ERROR }

    private final Variant variant;
    private final Role role;

    public MaterialButton(String text, Variant variant, Role role) {
        super(text);
        this.variant = variant;
        this.role = role;
        setFont(MaterialTheme.FONT_BUTTON);
        setFocusPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        if (variant == Variant.FAB) {
            setText(null);
            setPreferredSize(new Dimension(56, 56));
            setToolTipText(text);
            getAccessibleContext().setAccessibleName(text);
        } else {
            setText(text == null ? null : text.toUpperCase());
            setBorder(new EmptyBorder(9, 16, 9, 16));
        }
    }

    public static MaterialButton text(String label) {
        return new MaterialButton(label, Variant.TEXT, Role.PRIMARY);
    }

    public static MaterialButton contained(String label) {
        return new MaterialButton(label, Variant.CONTAINED, Role.PRIMARY);
    }

    public static MaterialButton danger(String label) {
        return new MaterialButton(label, Variant.TEXT, Role.ERROR);
    }

    public static MaterialButton fab(String tooltip) {
        return new MaterialButton(tooltip, Variant.FAB, Role.PRIMARY);
    }

    private Color baseColor() {
        return role == Role.ERROR ? MaterialTheme.ERROR : MaterialTheme.PRIMARY;
    }

    /** Text color: the role color on flat buttons, "on primary" on filled ones. */
    @Override
    public Color getForeground() {
        if (variant == null) {
            return super.getForeground(); // still inside the superclass constructor
        }
        return variant == Variant.TEXT ? baseColor() : MaterialTheme.ON_PRIMARY;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        boolean pressed = getModel().isPressed();
        boolean hover = getModel().isRollover();
        Color base = baseColor();

        switch (variant) {
            case FAB -> {
                int dp = pressed ? 10 : hover ? 8 : 6;
                MaterialTheme.paintElevation(g2, 4, 4, w - 8, h - 8, w - 8, dp);
                g2.setColor(shade(base, pressed, hover));
                g2.fillOval(4, 4, w - 8, h - 8);
                g2.setColor(MaterialTheme.ON_PRIMARY);
                g2.setStroke(new java.awt.BasicStroke(2.4f, java.awt.BasicStroke.CAP_ROUND, java.awt.BasicStroke.JOIN_ROUND));
                int cx = w / 2, cy = h / 2, r = 7;
                g2.drawLine(cx - r, cy, cx + r, cy);
                g2.drawLine(cx, cy - r, cx, cy + r);
            }
            case CONTAINED -> {
                int dp = pressed ? 1 : hover ? 4 : 2;
                MaterialTheme.paintElevation(g2, 0, 0, w, h - 2, 8, dp);
                g2.setColor(shade(base, pressed, hover));
                g2.fillRoundRect(0, 0, w, h - 2, 8, 8);
            }
            case TEXT -> {
                if (pressed || hover || isFocusOwner()) {
                    g2.setColor(new Color(base.getRed(), base.getGreen(), base.getBlue(),
                            pressed ? 44 : hover ? 24 : 18));
                    g2.fillRoundRect(0, 0, w, h, 8, 8);
                }
            }
        }
        g2.dispose();
        super.paintComponent(g);
    }

    private static Color shade(Color c, boolean pressed, boolean hover) {
        if (pressed) return MaterialTheme.mix(c, Color.BLACK, 0.18f);
        if (hover) return MaterialTheme.mix(c, Color.WHITE, 0.10f);
        return c;
    }
}

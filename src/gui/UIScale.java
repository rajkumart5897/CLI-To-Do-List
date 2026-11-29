import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.util.function.Supplier;

/**
 * Sizing and drawing helpers for display scaling (see {@link UiScaleConfig}
 * for how the scale is chosen and why there are two layers).
 *
 * <p>On Windows/macOS, and for whole-number scales on Linux, the JDK
 * scales the whole UI and all of this is a no-op ({@link #factor()} is
 * 1.0). On Linux with a fractional scale the JDK cannot help, so the GUI
 * scales itself, following three rules:
 *
 * <ul>
 *   <li><b>Layout sizes</b> (padding, preferred sizes, row heights) go
 *       through {@link #dp(int)}.</li>
 *   <li><b>Text painted by Swing</b> (labels, the table, text fields,
 *       buttons) uses {@link #font(Font)}, a scaled copy of a base font.</li>
 *   <li><b>Shapes and text a component paints itself</b> are drawn in
 *       "dp space": {@link #dpGraphics(Graphics)} returns a graphics
 *       already scaled by {@link #factor()}, so the painting code keeps
 *       its original design-unit numbers and the base fonts.</li>
 * </ul>
 *
 * <p>Separately, {@link #fillHLine} and {@link Hairline} draw exact
 * one-device-pixel lines at any scale (a "1 unit" line at 125% is 1.25
 * pixels, which renders uneven and soft), and {@link #fitToScreen} caps
 * window sizes to the usable screen area.
 */
final class UiScale {
    private UiScale() {}

    // ---- app-level scaling (only does anything on Linux/BSD with a fractional scale) ----

    /** The scale this app applies itself; 1.0 when the JDK handles scaling. */
    static double factor() {
        return UiScaleConfig.appScale();
    }

    /** A length in design units (dp), as device-independent pixels for layout. */
    static int dp(int units) {
        return (int) Math.round(units * factor());
    }

    /** A copy of {@code base} scaled for text that Swing itself paints. */
    static Font font(Font base) {
        double f = factor();
        return f == 1.0 ? base : base.deriveFont((float) (base.getSize2D() * f));
    }

    /**
     * A copy of {@code g} scaled into dp space, for components that paint
     * their own shapes and text. Draw with base (unscaled) fonts and design
     * units; use {@link #dpWidth} / {@link #dpHeight} for the size. Dispose
     * it when done.
     */
    static Graphics2D dpGraphics(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        double f = factor();
        if (f != 1.0) {
            g2.scale(f, f);
        }
        return g2;
    }

    /** The component's width in dp (rounded up so a filled shape never leaves a gap). */
    static int dpWidth(Component c) {
        return (int) Math.ceil(c.getWidth() / factor());
    }

    /** The component's height in dp (rounded up so a filled shape never leaves a gap). */
    static int dpHeight(Component c) {
        return (int) Math.ceil(c.getHeight() / factor());
    }

    /** A device-pixel x (e.g. from a mouse event) converted to dp. */
    static int toDp(int devicePixels) {
        return (int) Math.floor(devicePixels / factor());
    }

    /** The total scale the UI is actually rendered at: the JDK's times the app's (1.0 = 100%). */
    static double effective() {
        try {
            if (!GraphicsEnvironment.isHeadless()) {
                GraphicsConfiguration gc = GraphicsEnvironment.getLocalGraphicsEnvironment()
                        .getDefaultScreenDevice().getDefaultConfiguration();
                double s = gc.getDefaultTransform().getScaleX();
                if (s > 0) {
                    return s * factor();
                }
            }
        } catch (RuntimeException ignored) {
            // fall through to 100%
        }
        return 1.0;
    }

    // ---- window sizing ----

    /**
     * Caps a window's minimum and initial size to the screen's usable area
     * (already in logical units, so it accounts for the scale), then sizes
     * it.
     */
    static void fitToScreen(Window window, int width, int height, int minWidth, int minHeight) {
        int maxW = Integer.MAX_VALUE;
        int maxH = Integer.MAX_VALUE;
        try {
            if (!GraphicsEnvironment.isHeadless()) {
                Rectangle usable = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
                maxW = (int) (usable.width * 0.95);
                maxH = (int) (usable.height * 0.95);
            }
        } catch (RuntimeException ignored) {
            // keep the uncapped sizes
        }
        window.setMinimumSize(new Dimension(Math.min(minWidth, maxW), Math.min(minHeight, maxH)));
        window.setSize(Math.min(width, maxW), Math.min(height, maxH));
    }

    // ---- pixel-exact hairlines ----

    /** Size of one device pixel in the current logical units (1.0 at 100%, 0.8 at 125%). */
    static double pixel(Graphics2D g) {
        double s = Math.abs(g.getTransform().getScaleY());
        return s > 0 ? 1.0 / s : 1.0;
    }

    /** Snaps a logical y to the device pixel grid. */
    private static double snapY(Graphics2D g, double y) {
        AffineTransform t = g.getTransform();
        double s = t.getScaleY();
        if (s == 0) {
            return y;
        }
        return (Math.round(s * y + t.getTranslateY()) - t.getTranslateY()) / s;
    }

    /**
     * Fills a one-device-pixel-thick horizontal line whose top edge is at
     * logical {@code y}, snapped to the pixel grid so it is exactly one
     * crisp pixel at 100%, 125%, 150%, or any other scale.
     */
    static void fillHLine(Graphics2D g, Color color, double x, double y, double width) {
        Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
        g.setColor(color);
        g.fill(new Rectangle2D.Double(x, snapY(g, y), width, pixel(g)));
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                aa == null ? RenderingHints.VALUE_ANTIALIAS_DEFAULT : aa);
    }

    /**
     * A one-device-pixel hairline along a component's bottom edge. The
     * colour is read when painting, so it follows light/dark switches.
     */
    static final class Hairline implements Border {
        private static final Insets INSETS = new Insets(0, 0, 1, 0);
        private final Supplier<Color> color;

        Hairline(Supplier<Color> color) {
            this.color = color;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            fillHLine(g2, color.get(), x, y + height - 1, width);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return INSETS;
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}

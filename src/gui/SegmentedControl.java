import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Area;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * A pill-shaped single-choice control: a row of segments (text, an icon
 * glyph, or both) where exactly one is selected. Used for the theme
 * toggle, the task filter, and the priority picker. Painted by hand from
 * {@link MaterialTheme} colors at paint time, so it follows light/dark
 * switches with no extra wiring. Click a segment, or Tab to the control
 * and use the left/right arrow keys.
 */
public final class SegmentedControl<T> extends JComponent {

    /** Draws a small icon centered on (cx, cy) in the given color. */
    public interface Glyph {
        void paint(Graphics2D g, float cx, float cy, Color color);
    }

    public record Segment<T>(T value, String label, Glyph glyph, String tooltip) {
        public static <T> Segment<T> text(T value, String label) {
            return new Segment<>(value, label, null, null);
        }

        public static <T> Segment<T> icon(T value, Glyph glyph, String tooltip) {
            return new Segment<>(value, null, glyph, tooltip);
        }
    }

    private static final int HEIGHT = 32;
    private static final int PAD = 14;
    private static final int ICON_W = 38;

    private final List<Segment<T>> segments;
    private final List<Consumer<T>> listeners = new ArrayList<>();
    private int selected;
    private int hover = -1;

    public SegmentedControl(List<Segment<T>> segments, T initial) {
        this.segments = List.copyOf(segments);
        this.selected = Math.max(0, indexOf(initial));
        setFont(MaterialTheme.FONT_BUTTON);
        setOpaque(false);
        setFocusable(true);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) {
                int i = segmentAt(e.getX());
                if (i >= 0) select(i);
            }
            @Override public void mouseExited(MouseEvent e) {
                hover = -1;
                repaint();
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override public void mouseMoved(MouseEvent e) {
                int i = segmentAt(e.getX());
                if (i != hover) {
                    hover = i;
                    repaint();
                }
            }
        });
        addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e) { repaint(); }
        });
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_LEFT, 0), "prev");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_RIGHT, 0), "next");
        getActionMap().put("prev", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { select(Math.max(0, selected - 1)); }
        });
        getActionMap().put("next", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { select(Math.min(segments.size() - 1, selected + 1)); }
        });
    }

    public void addChangeListener(Consumer<T> l) {
        listeners.add(l);
    }

    public T getSelectedValue() {
        return segments.get(selected).value();
    }

    /** Selects a value without notifying listeners (e.g. to initialize from stored state). */
    public void setSelectedValue(T value) {
        int i = indexOf(value);
        if (i >= 0 && i != selected) {
            selected = i;
            repaint();
        }
    }

    public void setAccessibleName(String name) {
        getAccessibleContext().setAccessibleName(name);
    }

    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJComponent() {
                @Override public AccessibleRole getAccessibleRole() {
                    return AccessibleRole.PANEL;
                }
                @Override public String getAccessibleDescription() {
                    Segment<T> cur = segments.get(selected);
                    return "Selected: " + (cur.tooltip() != null ? cur.tooltip() : cur.label());
                }
            };
        }
        return accessibleContext;
    }

    private int indexOf(T value) {
        for (int i = 0; i < segments.size(); i++) {
            if (segments.get(i).value().equals(value)) return i;
        }
        return -1;
    }

    private void select(int i) {
        if (i == selected) return;
        selected = i;
        repaint();
        T v = segments.get(i).value();
        for (Consumer<T> l : new ArrayList<>(listeners)) l.accept(v);
    }

    // ---- geometry ----

    private int segmentWidth(int i) {
        Segment<T> s = segments.get(i);
        if (s.label() == null) return ICON_W;
        FontMetrics fm = getFontMetrics(getFont());
        return fm.stringWidth(s.label()) + PAD * 2;
    }

    private int segmentAt(int x) {
        int left = 3;
        for (int i = 0; i < segments.size(); i++) {
            int w = segmentWidth(i);
            if (x >= left && x < left + w) return i;
            left += w;
        }
        return -1;
    }

    @Override
    public Dimension getPreferredSize() {
        int w = 6;
        for (int i = 0; i < segments.size(); i++) w += segmentWidth(i);
        return new Dimension(w, HEIGHT);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        int i = segmentAt(e.getX());
        return i < 0 ? null : segments.get(i).tooltip();
    }

    @Override
    public void addNotify() {
        super.addNotify();
        javax.swing.ToolTipManager.sharedInstance().registerComponent(this);
    }

    // ---- painting ----

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth();
        int h = getHeight();

        g2.setColor(MaterialTheme.SURFACE_VARIANT);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
        if (isFocusOwner()) {
            g2.setColor(MaterialTheme.PRIMARY);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, h - 2, h - 2));
        }

        g2.setFont(getFont());
        FontMetrics fm = g2.getFontMetrics();
        int left = 3;
        for (int i = 0; i < segments.size(); i++) {
            Segment<T> s = segments.get(i);
            int sw = segmentWidth(i);
            boolean sel = i == selected;
            if (sel) {
                g2.setColor(MaterialTheme.mix(MaterialTheme.SURFACE_VARIANT, MaterialTheme.PRIMARY,
                        MaterialTheme.DARK_ACTIVE ? 0.28f : 0.20f));
                g2.fill(new RoundRectangle2D.Float(left, 3, sw, h - 6, h - 6, h - 6));
            }
            Color fg = sel ? MaterialTheme.PRIMARY_VARIANT
                    : (i == hover ? MaterialTheme.ON_SURFACE_HIGH : MaterialTheme.ON_SURFACE_MED);
            float cx = left + sw / 2f;
            float cy = h / 2f;
            if (s.glyph() != null) {
                s.glyph().paint(g2, cx, cy, fg);
            }
            if (s.label() != null) {
                g2.setColor(fg);
                int tx = left + (sw - fm.stringWidth(s.label())) / 2;
                int ty = (h + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(s.label(), tx, ty);
            }
            left += sw;
        }
        g2.dispose();
    }

    // ---- icon glyphs (hand-drawn so no image files are needed) ----

    public static final Glyph SUN = (g, cx, cy, c) -> {
        g.setColor(c);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.fill(new Ellipse2D.Float(cx - 3.6f, cy - 3.6f, 7.2f, 7.2f));
        for (int i = 0; i < 8; i++) {
            double a = Math.PI / 4 * i;
            float x1 = cx + (float) Math.cos(a) * 5.8f, y1 = cy + (float) Math.sin(a) * 5.8f;
            float x2 = cx + (float) Math.cos(a) * 7.6f, y2 = cy + (float) Math.sin(a) * 7.6f;
            g.draw(new Line2D.Float(x1, y1, x2, y2));
        }
    };

    public static final Glyph MOON = (g, cx, cy, c) -> {
        g.setColor(c);
        Area moon = new Area(new Ellipse2D.Float(cx - 6.5f, cy - 6.5f, 13f, 13f));
        moon.subtract(new Area(new Ellipse2D.Float(cx - 2.2f, cy - 8.6f, 12f, 12f)));
        g.fill(moon);
    };

    public static final Glyph MONITOR = (g, cx, cy, c) -> {
        g.setColor(c);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new RoundRectangle2D.Float(cx - 7f, cy - 6.5f, 14f, 9.5f, 3f, 3f));
        g.draw(new Line2D.Float(cx, cy + 3f, cx, cy + 6.2f));
        g.draw(new Line2D.Float(cx - 3.6f, cy + 6.4f, cx + 3.6f, cy + 6.4f));
    };

    public static final Glyph SEARCH = (g, cx, cy, c) -> {
        g.setColor(c);
        g.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g.draw(new Ellipse2D.Float(cx - 5.5f, cy - 5.5f, 8.5f, 8.5f));
        g.draw(new Line2D.Float(cx + 1.2f, cy + 1.2f, cx + 5.6f, cy + 5.6f));
    };
}

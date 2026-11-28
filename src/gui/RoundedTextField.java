import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicTextFieldUI;
import java.awt.BasicStroke;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * A filled, rounded text field with an inline placeholder, drawn by hand
 * so it looks the same regardless of the active look and feel. It comes
 * in two shapes: a pill with a leading magnifier ({@link #search}, the
 * app-bar search box) and a softly-rounded form field ({@link #field},
 * used in dialogs). Colors are read from {@link MaterialTheme} at paint
 * time, so it follows light/dark switches.
 *
 * <p>It deliberately installs {@link BasicTextFieldUI}: Nimbus's text
 * field UI paints its own rectangular background even for a non-opaque
 * component, which showed up as square nubs poking out past the pill.
 */
public final class RoundedTextField extends JTextField {
    private final String placeholder;
    private final boolean pill;
    private final boolean searchIcon;
    private boolean ready; // false while still inside the JTextField constructor

    private RoundedTextField(int columns, String placeholder, boolean pill, boolean searchIcon) {
        super(columns);
        this.placeholder = placeholder;
        this.pill = pill;
        this.searchIcon = searchIcon;
        applyLook();
        ready = true;
    }

    /** The pill-shaped search box with a leading magnifier. */
    public static RoundedTextField search(int columns, String placeholder) {
        return new RoundedTextField(columns, placeholder, true, true);
    }

    /** A softly-rounded form field. */
    public static RoundedTextField field(int columns, String placeholder) {
        return new RoundedTextField(columns, placeholder, false, false);
    }

    @Override
    public void updateUI() {
        super.updateUI();
        if (ready) {
            applyLook();
        }
    }

    private void applyLook() {
        setUI(new BasicTextFieldUI());
        setOpaque(false);
        int left = searchIcon ? 38 : 14;
        setBorder(new EmptyBorder(8, left, 8, 14));
        setFont(MaterialTheme.FONT_BODY);
        setForeground(MaterialTheme.ON_SURFACE_HIGH);
        setCaretColor(MaterialTheme.PRIMARY);
        setSelectionColor(MaterialTheme.PRIMARY);
        setSelectedTextColor(MaterialTheme.ON_PRIMARY);
        setDisabledTextColor(MaterialTheme.ON_SURFACE_DISABLED);
    }

    /** Re-reads theme colors; called by owners from their theme-change listener. */
    public void restyle() {
        applyLook();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        int w = getWidth();
        int h = getHeight();
        float arc = pill ? h : 12;

        g2.setColor(MaterialTheme.SURFACE_VARIANT);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
        if (isFocusOwner()) {
            g2.setColor(MaterialTheme.PRIMARY);
            g2.setStroke(new BasicStroke(2f));
            g2.draw(new RoundRectangle2D.Float(1, 1, w - 2, h - 2, arc - 2, arc - 2));
        }
        if (searchIcon) {
            SegmentedControl.SEARCH.paint(g2, 20, h / 2f, MaterialTheme.ON_SURFACE_MED);
        }
        g2.dispose();

        super.paintComponent(g);

        if (getText().isEmpty() && placeholder != null) {
            Graphics2D pg = (Graphics2D) g.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pg.setColor(MaterialTheme.ON_SURFACE_DISABLED);
            pg.setFont(getFont());
            int textY = (h + pg.getFontMetrics().getAscent() - pg.getFontMetrics().getDescent()) / 2;
            pg.drawString(placeholder, getInsets().left, textY);
            pg.dispose();
        }
    }

    @Override
    public boolean isOpaque() {
        return false;
    }
}

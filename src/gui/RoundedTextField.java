import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/**
 * A pill-shaped white text field (the Material search box look) with an
 * inline placeholder, drawn by hand so it works the same regardless of
 * the active look and feel.
 */
public final class RoundedTextField extends JTextField {
    private final String placeholder;

    public RoundedTextField(int columns, String placeholder) {
        super(columns);
        this.placeholder = placeholder;
        setOpaque(false);
        setBorder(new EmptyBorder(7, 14, 7, 14));
        setBackground(Color.WHITE);
        setForeground(MaterialTheme.ON_SURFACE_HIGH);
        setCaretColor(MaterialTheme.PRIMARY);
        setFont(MaterialTheme.FONT_BODY);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getBackground());
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
        g2.dispose();
        super.paintComponent(g);
        if (getText().isEmpty() && !isFocusOwner() && placeholder != null) {
            Graphics2D pg = (Graphics2D) g.create();
            pg.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            pg.setColor(MaterialTheme.ON_SURFACE_DISABLED);
            pg.setFont(getFont());
            int textY = (getHeight() + pg.getFontMetrics().getAscent()) / 2 - 2;
            pg.drawString(placeholder, getInsets().left, textY);
            pg.dispose();
        }
    }

    @Override
    public boolean isOpaque() {
        return false;
    }
}

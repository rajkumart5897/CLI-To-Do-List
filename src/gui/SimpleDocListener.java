import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

/** A DocumentListener that runs the same callback for insert/remove/change — e.g. for a search field. */
public final class SimpleDocListener implements DocumentListener {
    private final Runnable callback;

    public SimpleDocListener(Runnable callback) {
        this.callback = callback;
    }

    @Override public void insertUpdate(DocumentEvent e) { callback.run(); }
    @Override public void removeUpdate(DocumentEvent e) { callback.run(); }
    @Override public void changedUpdate(DocumentEvent e) { callback.run(); }
}

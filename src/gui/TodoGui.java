import javax.swing.SwingUtilities;
import java.io.IOException;

/**
 * Entry point for the desktop GUI (`todo gui`), and the one class Main
 * calls into. Everything else under {@code src/gui} is assembled from
 * here: the Material 2 theme (light/dark/system, restored from the saved
 * preference), the splash screen, and the main window —
 * each its own file, so the GUI stays organized as it grows instead of
 * living in one large class.
 */
public final class TodoGui {
    private TodoGui() {}

    public static void launch() {
        MaterialTheme.apply(GuiSettings.loadThemeMode());

        // Same file the CLI uses -- AuthSession.currentTaskFile() falls back
        // to TaskStorage.defaultLocation() when nobody is logged in, so the
        // GUI and CLI always agree on one task list for the active identity.
        TaskStorage storage = new TaskStorage(AuthSession.currentTaskFile());
        TaskBoard board = new TaskBoard(storage);
        try {
            board.load();
        } catch (IOException e) {
            System.err.println("Warning: could not read saved tasks (" + e.getMessage() + "). Starting fresh.");
        }

        SwingUtilities.invokeLater(() ->
                SplashScreen.showThen(() -> new MainWindow(board).show()));
    }
}

import wordle.ui.GameWindow;
import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Prevents the OS from erasing the window background between paints,
        // which eliminates the white-flash flicker during window resize on Windows.
        System.setProperty("sun.awt.noerasebackground", "true");
        SwingUtilities.invokeLater(GameWindow::new);
    }
}

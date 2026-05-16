
import javax.swing.*;
import java.awt.*;

/**
 * The QCSSplash class represents a splash screen window displayed at application startup.
 * <p>
 * It shows the application logo along with the team identification for a fixed duration
 * before launching the main application window.
 * 
 * <p>Responsibilities include:
 * <ul>
 *     <li>Displaying the splash image and team label.</li>
 *     <li>Automatically closing after a defined period.</li>
 * </ul>
 * @version 1.0
 * @since Summer 2025
 */
public class QCSSplash extends JWindow {
    private static final int SPLASH_TIME = 900000000; // 3 seconds

    /**
     * Constructs the splash screen window with an image and a team label.
     */
    public QCSSplash() {
        ImageIcon icon = new ImageIcon("QClogo.jpg"); // Change to resource if needed
        JLabel img = new JLabel(icon);
        JLabel teamLabel = new JLabel("[Team: Amine, Sharbel]", SwingConstants.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(img, BorderLayout.CENTER);
        panel.add(teamLabel, BorderLayout.SOUTH);

        add(panel);
        pack();
        setLocationRelativeTo(null);
    }
    
    /**
     * Displays the splash screen for the predefined amount of time.
     * After the time elapses, the splash screen automatically hides itself.
     */
    public void showSplash() {
        setVisible(true);
        new javax.swing.Timer(SPLASH_TIME, e -> setVisible(false)).start();
    }
}

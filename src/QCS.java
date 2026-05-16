

import javax.swing.*;

/**
 * The QCS class represents the main entry point for the Quantum Circuit Simulator application.
 * <p>
 * It initializes the application following the MVC (Model-View-Controller) pattern:
 * <ul>
 *     <li>Displays a splash screen for a brief moment on startup.</li>
 *     <li>Creates the model, view, and controller components.</li>
 *     <li>Handles initialization errors gracefully with a dialog message.</li>
 * </ul>
 * 
 * @version 1.0
 * @since Summer 2025
 */
public class QCS {
	  /**
     * The main method that starts the Quantum Circuit Simulator application.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        // Show splash screen
        QCSSplash splash = new QCSSplash();
        splash.showSplash();

        // Launch GUI on EDT after splash delay
        SwingUtilities.invokeLater(() -> {
            try {
                QCSModel model = new QCSModel();
                QCSView view = new QCSView(model);
                new QCSController(model, view);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, 
                    "Failed to initialize application: " + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
                System.exit(1);
            } finally {
                splash.dispose();
            }
        });
    }
}
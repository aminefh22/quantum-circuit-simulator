
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;

/**
 * The QCSController class connects the QCSModel and QCSView components,
 * handling all user actions and application logic in the Quantum Circuit Simulator.
 * <p>
 * It follows the Controller role in the MVC architecture and includes:
 * <ul>
 *     <li>Event handling for buttons and menu actions.</li>
 *     <li>Managing circuit saving and loading from files.</li>
 *     <li>Updating the view when the model changes (such as grid updates).</li>
 *     <li>Color customization for gate buttons.</li>
 * </ul>
 * 
 * @version 1.0
 * @since Summer 2025
 */
public class QCSController {
    private final QCSModel model;
    private final QCSView view;

    /**
     * Constructs the controller, wires model and view together, and registers event handlers.
     * 
     * @param m the model component (QCSModel)
     * @param v the view component (QCSView)
     */
    public QCSController(QCSModel m, QCSView v) {
        this.model = m;
        this.view = v;
        registerHandlers();

        model.addPropertyChangeListener(e -> {
            if ("codeUpdate".equals(e.getPropertyName())) {
                updateCodeArea();
            } else if (QCSModel.PROP_CUSTOM_GATES.equals(e.getPropertyName())) {
                view.updateGateButtons();
            }
        });
    }

    /**
     * Registers all UI button handlers and event listeners.
     * This includes actions such as saving/loading files, color picking,
     * resetting the grid, and updating qubit/step counts.
     */
    private void registerHandlers() {
        // Label buttons
        view.newBtn.setText("New");
        view.resetBtn.setText("Clear");
        view.stepBtn.setText("Step");
        view.setQubitsBtn.setText("Set Qubits");
        view.setStepsBtn.setText("Set Steps");
        view.loadFileBtn.setText("Load");
        view.saveFileBtn.setText("Save");
        view.colorChooserBtn.setText("Color");
        
        
        view.createGateBtn.setText("Create");
        view.createGateBtn.addActionListener(e -> view.showCreateGateDialog());

        // New button
        view.newBtn.addActionListener(e -> view.clearGrid());

        // Clear button
        view.resetBtn.addActionListener(e -> {
            view.clearGrid();
            updateCodeArea();
        });

        // Updated Color chooser button
        view.colorChooserBtn.addActionListener(e -> {
            // First show gate selection dialog
            String[] gateOptions = model.getGateColors().keySet().toArray(new String[0]);
            String selectedGate = (String) JOptionPane.showInputDialog(
                null,
                "Select a gate to change its color:",
                "Gate Selection",
                JOptionPane.PLAIN_MESSAGE,
                null,
                gateOptions,
                gateOptions[0]
            );
            
            if (selectedGate != null) {
                // Then show color chooser for the selected gate
                Color currentColor = Color.decode(model.getGateColors().get(selectedGate));
                Color chosenColor = JColorChooser.showDialog(
                    null, 
                    "Choose Color for " + selectedGate + " Gate", 
                    currentColor
                );
                
                if (chosenColor != null) {
                    // Update the color in the model
                    String hexColor = String.format("#%02x%02x%02x", 
                        chosenColor.getRed(), 
                        chosenColor.getGreen(), 
                        chosenColor.getBlue());
                    model.getGateColors().put(selectedGate, hexColor);
                    
                    // Update all buttons with this gate in the grid
                    for (int row = 0; row < view.gridButtons.length; row++) {
                        for (int col = 0; col < view.gridButtons[row].length; col++) {
                            JButton btn = view.gridButtons[row][col];
                            if (selectedGate.equals(btn.getText())) {
                                btn.setBackground(chosenColor);
                            }
                        }
                    }
                    
                    // Update the gate buttons in the left panel
                    Component[] components = ((Container) view.getContentPane().getComponent(1)).getComponents();
                    for (Component comp : components) {
                        if (comp instanceof JPanel) {
                            Component[] buttons = ((JPanel)comp).getComponents();
                            for (Component button : buttons) {
                                if (button instanceof JButton) {
                                    JButton gateBtn = (JButton)button;
                                    if (selectedGate.equals(gateBtn.getText())) {
                                        gateBtn.setBackground(chosenColor);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        });

        // Save button
        view.saveFileBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showSaveDialog(null) == JFileChooser.APPROVE_OPTION) {
                saveCircuitToFile(fc.getSelectedFile());
            }
        });

        // Load button
        view.loadFileBtn.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            if (fc.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) {
                loadCircuitFromFile(fc.getSelectedFile());
            }
        });

        // Set qubits
        view.setQubitsBtn.addActionListener(e -> {
            String s = JOptionPane.showInputDialog(view, "Enter number of qubits:", model.getQubitCount());
            try {
                if (s != null) model.setQubitCount(Integer.parseInt(s));
            } catch (Exception ex) {
                handleError("Invalid qubit count.");
            }
        });

        // Set steps
        view.setStepsBtn.addActionListener(e -> {
            String s = JOptionPane.showInputDialog(view, "Enter number of steps:", model.getStepCount());
            try {
                if (s != null) model.setStepCount(Integer.parseInt(s));
            } catch (Exception ex) {
                handleError("Invalid step count.");
            }
        });
    }

    /**
     * Saves the current circuit layout from the grid to a specified file.
     * 
     * @param file the file where the circuit layout will be saved
     */
    public void saveCircuitToFile(File file) {
        try (PrintWriter pw = new PrintWriter(file)) {
            for (int row = 0; row < view.gridButtons.length; row++) {
                for (int col = 0; col < view.gridButtons[row].length; col++) {
                    JButton btn = view.gridButtons[row][col];
                    String label = btn.getText();
                    if (!label.isEmpty()) {
                        pw.printf("%d,%d,%s%n", row, col, label);
                    }
                }
            }
            JOptionPane.showMessageDialog(null, "Circuit saved to: " + file.getName());
            updateCodeArea();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Error saving file: " + e.getMessage());
        }
    }

    /**
     * Loads a circuit layout from a specified file into the grid.
     * 
     * @param file the file containing the circuit layout to load
     */
    public void loadCircuitFromFile(File file) {
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            view.clearGrid();
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3) {
                    int row = Integer.parseInt(parts[0]);
                    int col = Integer.parseInt(parts[1]);
                    String gate = parts[2];
                    JButton btn = view.gridButtons[row][col];
                    btn.setText(gate);
                    btn.setBackground(Color.decode(model.getGateColors().getOrDefault(gate, "#FFAAAA")));
                }
            }
            JOptionPane.showMessageDialog(null, "Circuit loaded from: " + file.getName());
            updateCodeArea();
        } catch (IOException | NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Error loading file: " + e.getMessage());
        }
    }
    
    /**
     * Handles application-level errors by showing an error dialog using a custom exception.
     * 
     * @param msg the error message to display
     */
    private void handleError(String msg) {
        try {
            throw new QCSException(msg);
        } catch (QCSException ex) {
            JOptionPane.showMessageDialog(view, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Updates the file area text display with the current circuit layout
     * based on the grid state in the view.
     */
    public void updateCodeArea() {
        StringBuilder code = new StringBuilder();
        for (int row = 0; row < view.gridButtons.length; row++) {
            for (int col = 0; col < view.gridButtons[row].length; col++) {
                JButton btn = view.gridButtons[row][col];
                String label = btn.getText();
                if (!label.isEmpty()) {
                    // Extract just the gate name without qubit count
                    String gateName = label.split(" ")[0];
                    code.append(String.format("q[%d] -> %s at step %d%n", row, gateName, col));
                }
            }
        }
        view.fileArea.setText(code.toString());
    }
}
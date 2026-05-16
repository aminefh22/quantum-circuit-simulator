
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

/**
 * The QCSView class represents the View component in the Quantum Circuit Simulator
 * following the MVC architecture. It defines and manages all GUI elements using Swing components.
 * 
 * Responsibilities include:
 * 
 *     <li>Building the main window layout, menus, and controls.</li>
 *     <li>Displaying the quantum circuit grid and updating its contents.</li>
 *     <li>Managing localization and appearance settings (Look and Feel, language).</li>
 *     <li>Handling color customization and dynamic graphic updates.</li>
 *     <li>Displaying file content and user messages.</li>
 * 
 * @version 1.0
 * @since Summer 2025
 */
public class QCSView extends JFrame {
    public Color defaultGridColor = Color.LIGHT_GRAY;
    public JButton[][] gridButtons;
    JPanel gridPanel = new JPanel();
    JTextArea messageArea = new JTextArea(4, 30);
    public JTextArea fileArea = new JTextArea();
    JLabel stepLabel = new JLabel();
    private JFrame frame;
    private Map<String, JButton> gateButtons = new HashMap<>();

    public JButton newBtn = new JButton();
    public JButton stepBtn = new JButton();
    public JButton resetBtn = new JButton();
    public JButton setQubitsBtn = new JButton();
    public JButton setStepsBtn = new JButton();
    public JButton loadFileBtn = new JButton();
    public JButton colorChooserBtn = new JButton();
    public JButton saveFileBtn = new JButton();
    public JMenuItem aboutItem = new JMenuItem("About");
    public JMenuItem exitItem = new JMenuItem("Exit");
    public JButton createGateBtn = new JButton();

    private ImageIcon aboutIcon;
    private ResourceBundle messages;
    private int stepCount = 5;
    private Locale currentLocale = Locale.ENGLISH;
    private JMenu fileMenu, settingsMenu, helpMenu;
    private final QCSModel model;
    private ResourceBundle bundle;

    /**
     * Constructor that initializes the Quantum Circuit Simulator GUI.
     * 
     * @param model the QCSModel instance containing circuit configuration and properties
     */
    public QCSView(QCSModel model) {
        super("Quantum Circuit Simulator");
        this.model = model;
        bundle = loadBundle(model.getLocale());
        initGUI();
        applyLocale();
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);

        model.addPropertyChangeListener(e -> {
            switch (e.getPropertyName()) {
                case QCSModel.PROP_LOCALE -> {
                    bundle = loadBundle(model.getLocale());
                    applyLocale();
                }
                case QCSModel.PROP_QUBITS, QCSModel.PROP_STEPS -> rebuildGrid();
            }
        });
    }

    /**
     * Initializes the GUI components, layout, and event listeners.
     */
    private void initGUI() {
        setLayout(new BorderLayout());
        setResizable(true);

        ImageIcon rawIcon = new ImageIcon("qcs.jpg");
        Image scaledImage = rawIcon.getImage().getScaledInstance(320, 60, Image.SCALE_SMOOTH);
        aboutIcon = rawIcon;
        JLabel centerImageLabel = new JLabel(new ImageIcon(scaledImage), JLabel.CENTER);
        centerImageLabel.setCursor(new Cursor(Cursor.HAND_CURSOR));
        centerImageLabel.setToolTipText("Click for About");
        centerImageLabel.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                showAboutDialog();
            }
        });
        JPanel topBanner = new JPanel(new BorderLayout());
        topBanner.add(centerImageLabel, BorderLayout.CENTER);
        add(topBanner, BorderLayout.NORTH);

        JMenuBar menuBar = new JMenuBar();
        fileMenu = new JMenu();
        settingsMenu = new JMenu();
        helpMenu = new JMenu();

        JMenu languageMenu = new JMenu("Language");
        JMenuItem englishItem = new JMenuItem("English");
        JMenuItem frenchItem = new JMenuItem("Français");
        englishItem.addActionListener(e -> switchLanguage(Locale.ENGLISH));
        frenchItem.addActionListener(e -> switchLanguage(Locale.FRENCH));
        languageMenu.add(englishItem);
        languageMenu.add(frenchItem);

        JMenu appearanceMenu = new JMenu("Appearance");
        for (UIManager.LookAndFeelInfo look : UIManager.getInstalledLookAndFeels()) {
            JMenuItem item = new JMenuItem(look.getName());
            item.addActionListener(e -> switchLookAndFeel(look.getClassName()));
            appearanceMenu.add(item);
        }

        settingsMenu.add(languageMenu);
        settingsMenu.add(appearanceMenu);
        helpMenu.add(aboutItem);
        fileMenu.add(exitItem);

        menuBar.add(fileMenu);
        menuBar.add(settingsMenu);
        menuBar.add(helpMenu);
        setJMenuBar(menuBar);

        JPanel left = new JPanel();
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        left.setPreferredSize(new Dimension(180, 600));
        add(left, BorderLayout.WEST);

        left.add(new JLabel(bundle.getString("label.gates"), JLabel.CENTER));
        addGateButtons(left, "label.singleQubit", new String[]{"I", "X", "Y", "Z", "H", "S", "T", "U"});
        addGateButtons(left, "label.multiQubit", new String[]{"CX", "SWAP", "CU", "CCX"});
        addGateButtons(left, "label.operations", new String[]{"BARRIER"});

        add(gridPanel, BorderLayout.CENTER);

        JPanel right = new JPanel(new BorderLayout());
        right.setPreferredSize(new Dimension(250, 600));

        fileArea.setEditable(false);
        fileArea.setBorder(new TitledBorder("Code"));
        JScrollPane fileScroll = new JScrollPane(fileArea);

        loadFileBtn.setText("Load File");
        JPanel filePanel = new JPanel(new BorderLayout());
        filePanel.add(loadFileBtn, BorderLayout.NORTH);
        filePanel.add(fileScroll, BorderLayout.CENTER);

        JLabel graphic = new JLabel();
        try { graphic.setIcon(new ImageIcon("graphic.jpg")); }
        catch (Exception ex) { graphic.setText("[Image missing]"); }
        graphic.setHorizontalAlignment(JLabel.CENTER);
        graphic.setBorder(new TitledBorder("Quantum Probabilities"));

        right.add(filePanel, BorderLayout.CENTER);
        right.add(graphic, BorderLayout.SOUTH);
        add(right, BorderLayout.EAST);

        JPanel bottom = new JPanel(new BorderLayout());
        JPanel controls = new JPanel();
        controls.add(newBtn);
        controls.add(stepBtn);
        controls.add(resetBtn);
        controls.add(colorChooserBtn);
        controls.add(saveFileBtn);
        controls.add(stepLabel);
        controls.add(setQubitsBtn);
        controls.add(setStepsBtn);
        controls.add(createGateBtn);

        messageArea.setEditable(false);
        messageArea.setBorder(new TitledBorder("Messages"));
        JScrollPane msgScroll = new JScrollPane(messageArea);

        bottom.add(controls, BorderLayout.NORTH);
        bottom.add(new JLabel("Tensor Product: |0...0⟩", SwingConstants.CENTER), BorderLayout.CENTER);
        bottom.add(msgScroll, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        rebuildGrid();
    }

    /**
     * Adds a set of gate buttons to a given panel in the interface.
     * <p>
     * Each button represents a quantum gate. When clicked, the button updates
     * the selected gate in the model. Button colors are initialized based on
     * the model's gate color settings.
     *
     * @param parent     the parent JPanel where the gate buttons panel will be added
     * @param bundleKey  the key used to retrieve the localized title for the gate group
     * @param gates      an array of gate names to create buttons for
     */
    private void addGateButtons(JPanel parent, String bundleKey, String[] gates) {
        JPanel pane = new JPanel(new GridLayout(gates.length, 1));
        pane.setBorder(BorderFactory.createTitledBorder(bundle.getString(bundleKey)));
        for (String g : gates) {
            JButton b = new JButton(getGateDisplayText(g));
            b.setBackground(Color.decode(model.getGateColors().get(g)));
            b.addActionListener(e -> model.setSelectedGate(g));
            pane.add(b);
        }
        parent.add(pane);
    }

    /**
     * Gets the display text for a gate including its qubit count
     */
    private String getGateDisplayText(String gateName) {
        if (model.isCustomGate(gateName)) {
            int qubitCount = model.getCustomGates().get(gateName);
            return String.format("%s (%d)", gateName, qubitCount);
        }
        
        // Handle standard multi-qubit gates
        switch (gateName) {
            case "CX":
            case "SWAP":
            case "CU":
            case "CCX":
                return String.format("%s (2)", gateName);
            default:
                return String.format("%s (1)", gateName);
        }
    }
    /**
     * Updates the graphic visualization panel with simulated quantum states.
     * 
     * @param states a map containing qubit indices and their respective states
     */
    public void updateGraphicVisualization(Map<Integer, String> states) {
        JLabel graphic = (JLabel) ((JPanel) getContentPane().getComponent(2)).getComponent(1);
        StringBuilder sb = new StringBuilder("<html><center>Quantum States<br>");
        states.forEach((qubit, state) ->
            sb.append("Q").append(qubit).append(": ").append(state).append("<br>"));
        sb.append("</center></html>");
        graphic.setText(sb.toString());
    }

    /**
     * Displays the About dialog showing application information.
     */
    private void showAboutDialog() {
        Image largeImage = aboutIcon.getImage().getScaledInstance(400, 80, Image.SCALE_SMOOTH);
        ImageIcon largeIcon = new ImageIcon(largeImage);
        JLabel imageLabel = new JLabel(largeIcon, JLabel.CENTER);
        JLabel textLabel = new JLabel("<html><center><h3>Quantum Circuit Simulator</h3>" + 
            "<p>A simple quantum circuit simulator for educational purposes</p>" + 
            "<p>Version: 1.0</p><p>2025</p></center></html>", JLabel.CENTER);

        JButton okBtn = new JButton("OK");
        okBtn.addActionListener(e -> SwingUtilities.getWindowAncestor(okBtn).dispose());

        JPanel buttonPanel = new JPanel(); // Added missing declaration
        buttonPanel.add(okBtn);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        panel.add(imageLabel, BorderLayout.NORTH);
        panel.add(textLabel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        JDialog dialog = new JDialog(this, "About", true);
        dialog.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        dialog.setSize(450, 320);
        dialog.setResizable(false);
        dialog.setLocationRelativeTo(this);
        dialog.setContentPane(panel);
        dialog.setVisible(true);
    }

    /**
     * Rebuilds the grid panel based on the current number of qubits and steps.
     */
    public void rebuildGrid() {
        gridPanel.removeAll();
        int rows = model.getQubitCount();
        int cols = model.getStepCount();
        gridPanel.setLayout(new GridLayout(rows, cols, 5, 5));
        gridButtons = new JButton[rows][cols];

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                JButton btn = new JButton();
                btn.setBackground(defaultGridColor);
                btn.addActionListener(e -> {
                    String gate = model.getSelectedGate();
                    if (gate != null) {
                        btn.setText(getGateDisplayText(gate));
                        btn.setBackground(Color.decode(model.getGateColors().getOrDefault(gate, "#FFAAAA")));
                        appendMessage("Placed " + getGateDisplayText(gate));
                        model.firePropertyChange("codeUpdate", null, null);
                    }
                });
                gridPanel.add(btn);
                gridButtons[r][c] = btn;
            }
        }
        gridPanel.revalidate();
        gridPanel.repaint();
    }

    /**
     * Clears the circuit grid, resetting all cells to default values.
     */
    public void clearGrid() {
        for (int r = 0; r < gridButtons.length; r++) {
            for (int c = 0; c < gridButtons[r].length; c++) {
                gridButtons[r][c].setText("");
                gridButtons[r][c].setBackground(defaultGridColor);
            }
        }
    }

    /**
     * Switches the application's Look and Feel theme.
     * 
     * @param className the fully qualified class name of the Look and Feel to apply
     */
    private void switchLookAndFeel(String className) {
        try {
            UIManager.setLookAndFeel(className);
            SwingUtilities.updateComponentTreeUI(this);
        } catch (Exception e) {
            log("Failed to apply theme");
        }
    }

    /**
     * Logs a message to the message area in the user interface.
     * <p>
     * If the message area is not available, outputs the message to the system console.
     *
     * @param msg the message to log
     */
    private void log(String msg) {
        if (messageArea != null)
            messageArea.append(msg + "\n");
        else
            System.out.println(msg);
    }

    /**
     * Loads the language resource bundle for the specified locale.
     * <p>
     * If the resource bundle is not found, sets {@code messages} to {@code null}
     * and logs a warning message.
     *
     * @param locale the Locale to load the language resource bundle for
     */
    private void loadLanguage(Locale locale) {
        try {
            messages = ResourceBundle.getBundle("QCSMessages", locale);
        } catch (Exception e) {
            messages = null;
            log("Language bundle not found: " + locale);
        }
    }

    /**
     * Updates all interface text labels based on the currently loaded language bundle.
     * <p>
     * This method refreshes menu items, buttons, and labels with localized strings
     * retrieved from the {@code messages} resource bundle. It is called whenever the
     * application language changes or when localization needs to be reapplied.
     * <p>
     * If {@code messages} is {@code null}, the method does nothing.
     */
    private void updateTextLabels() {
        if (messages == null) return;
        fileMenu.setText(messages.getString("menu.file"));
        settingsMenu.setText(messages.getString("menu.settings"));
        helpMenu.setText(messages.getString("menu.help"));
        newBtn.setText(messages.getString("button.newCircuit"));
        stepBtn.setText(messages.getString("button.step"));
        resetBtn.setText(messages.getString("button.reset"));
        setQubitsBtn.setText(messages.getString("button.setQubits"));
        setStepsBtn.setText(messages.getString("button.setSteps"));
        stepLabel.setText(messages.getString("label.step") + stepCount);
    }

    /**
     * Switches the application language using the specified locale.
     * 
     * @param locale the Locale to apply
     */
    private void switchLanguage(Locale locale) {
        currentLocale = locale;
        loadLanguage(locale);
        updateTextLabels();
        log("Language: " + locale.getLanguage());
    }


    /**
     * Applies the currently loaded locale settings to all relevant interface components.
     */
    private void applyLocale() {
        fileMenu.setText(bundle.getString("menu.file"));
        settingsMenu.setText(bundle.getString("menu.settings"));
        helpMenu.setText(bundle.getString("menu.help"));
        newBtn.setText(bundle.getString("button.newCircuit"));
        stepBtn.setText(bundle.getString("button.step"));
        resetBtn.setText(bundle.getString("button.reset"));
        setQubitsBtn.setText(bundle.getString("button.setQubits"));
        setStepsBtn.setText(bundle.getString("button.setSteps"));
    }

    /**
     * Loads a resource bundle file for the specified locale.
     * 
     * @param loc the Locale for which to load the resource bundle
     * @return the loaded ResourceBundle
     */
    private ResourceBundle loadBundle(Locale loc) {
        try {
            return ResourceBundle.getBundle("QCSMessages", loc);
        } catch (Exception e) {
            return null;
        }
    }
    public void showCreateGateDialog() {
        JTextField nameField = new JTextField();
        JSpinner qubitSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        
        JPanel panel = new JPanel(new GridLayout(2, 2));
        panel.add(new JLabel("Gate Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Qubit Count:"));
        panel.add(qubitSpinner);
        
        int result = JOptionPane.showConfirmDialog(
            this, panel, "Create Custom Gate", 
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        
        if (result == JOptionPane.OK_OPTION) {
            String name = nameField.getText().trim();
            int qubits = (Integer)qubitSpinner.getValue();
            if (!name.isEmpty() && !model.getGateColors().containsKey(name)) {
                model.addCustomGate(name, qubits);
                appendMessage("Created custom gate: " + name);
                updateGateButtons();
            } else {
                appendMessage("Invalid gate name or name already exists");
            }
        }
    }

    /**
     * Updates the gate buttons including custom gates
     */
    void updateGateButtons() {
        JPanel leftPanel = (JPanel) getContentPane().getComponent(1);
        leftPanel.removeAll();
        
        leftPanel.add(new JLabel(bundle.getString("label.gates"), JLabel.CENTER));
        addGateButtons(leftPanel, "label.singleQubit", new String[]{"I", "X", "Y", "Z", "H", "S", "T", "U"});
        addGateButtons(leftPanel, "label.multiQubit", new String[]{"CX", "SWAP", "CU", "CCX"});
        addGateButtons(leftPanel, "label.operations", new String[]{"BARRIER"});
        
        // Add custom gates section
        if (!model.getCustomGates().isEmpty()) {
            JPanel customPanel = new JPanel(new GridLayout(model.getCustomGates().size(), 1));
            customPanel.setBorder(BorderFactory.createTitledBorder("Custom Gates"));
            for (String gate : model.getCustomGates().keySet()) {
                JButton b = new JButton(getGateDisplayText(gate));
                b.setBackground(Color.decode(model.getGateColors().get(gate)));
                b.addActionListener(e -> model.setSelectedGate(gate));
                customPanel.add(b);
            }
            leftPanel.add(customPanel);
        }
        
        leftPanel.revalidate();
        leftPanel.repaint();
    }

    /**
     * Appends a message to the message area in the interface.
     * 
     * @param msg the message string to display
     */
    public void appendMessage(String msg) {
        messageArea.append(msg + "\n");
    }
}

import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * The QCSModel class represents the Model component in the Quantum Circuit Simulator
 * following the MVC architecture.
 * <p>
 * It stores and manages the core application data such as:
 * <ul>
 *     <li>Number of qubits and steps (circuit grid size).</li>
 *     <li>Currently selected gate for placement.</li>
 *     <li>Localization settings.</li>
 *     <li>Gate color configurations.</li>
 * </ul>
 * <p>
 * It also uses {@link java.beans.PropertyChangeSupport} to notify listeners (typically the View) 
 * about changes in the model's properties.
 * @version 1.0
 * @since Summer 2025
 */
public class QCSModel {
    public static final String PROP_LOCALE = "locale";
    public static final String PROP_QUBITS = "qubits";
    public static final String PROP_STEPS = "steps";
    public static final String PROP_CUSTOM_GATES = "customGates";

    private int qubitCount = 4;
    private int stepCount = 5;
    private String selectedGate = null;
    private Locale locale = Locale.ENGLISH;

    private final PropertyChangeSupport pcs = new PropertyChangeSupport(this);

    private final Map<String, String> gateColors = new HashMap<>();
    private final Map<String, Integer> customGates = new HashMap<>();

    /**
     * Constructs a new QCSModel with default values and gate colors.
     */
    public QCSModel() {
        // Default gate colors
        gateColors.put("I", "#FFCCCB");
        gateColors.put("X", "#FF9999");
        gateColors.put("Y", "#CCFFCC");
        gateColors.put("Z", "#9999FF");
        gateColors.put("H", "#CCCCFF");
        gateColors.put("S", "#FFB6C1");
        gateColors.put("T", "#FFD700");
        gateColors.put("U", "#FFA07A");

        gateColors.put("CX", "#FF9999");
        gateColors.put("SWAP", "#CCCCFF");
        gateColors.put("CU", "#FFD700");
        gateColors.put("CCX", "#CCFFCC");

        gateColors.put("BARRIER", "#A9A9A9");
    }

    /**
     * Gets the current number of qubits.
     *
     * @return the number of qubits
     */
    public int getQubitCount() {
        return qubitCount;
    }

    /**
     * Sets the number of qubits and fires a property change event.
     *
     * @param count the new number of qubits
     */
    public void setQubitCount(int count) {
        int old = this.qubitCount;
        this.qubitCount = count;
        pcs.firePropertyChange(PROP_QUBITS, old, count);
    }

    /**
     * Gets the current number of steps.
     *
     * @return the number of steps
     */
    public int getStepCount() {
        return stepCount;
    }

    /**
     * Sets the number of steps and fires a property change event.
     *
     * @param count the new number of steps
     */
    public void setStepCount(int count) {
        int old = this.stepCount;
        this.stepCount = count;
        pcs.firePropertyChange(PROP_STEPS, old, count);
    }

    /**
     * Gets the currently selected quantum gate.
     *
     * @return the selected gate as a String
     */
    public String getSelectedGate() {
        return selectedGate;
    }

    /**
     * Sets the currently selected quantum gate.
     *
     * @param gate the gate name to select
     */
    public void setSelectedGate(String gate) {
        this.selectedGate = gate;
    }

    /**
     * Gets the current locale used for localization.
     *
     * @return the current Locale
     */
    public Locale getLocale() {
        return locale;
    }

    /**
     * Sets the locale and fires a property change event.
     *
     * @param loc the new Locale to set
     */
    public void setLocale(Locale loc) {
        Locale old = this.locale;
        this.locale = loc;
        pcs.firePropertyChange(PROP_LOCALE, old, loc);
    }

    /**
     * Gets the map of gate colors.
     * 
     * @return a Map where keys are gate names and values are color codes in hex format
     */
    public Map<String, String> getGateColors() {
        return gateColors;
    }

    /**
     * Fires a manual property change event to notify listeners.
     * 
     * @param property the name of the property that changed
     * @param oldVal the old value
     * @param newVal the new value
     */
    public void firePropertyChange(String property, Object oldVal, Object newVal) {
        pcs.firePropertyChange(property, oldVal, newVal);
    }

    /**
     * Adds a property change listener.
     * 
     * @param listener the listener to add
     */
    public void addPropertyChangeListener(PropertyChangeListener listener) {
        pcs.addPropertyChangeListener(listener);
    }

    /**
     * Removes a property change listener.
     * 
     * @param listener the listener to remove
     */
    public void removePropertyChangeListener(PropertyChangeListener listener) {
        pcs.removePropertyChangeListener(listener);
    }
    public void addCustomGate(String name, int qubitCount) {
        customGates.put(name, qubitCount);
        gateColors.put(name, "#" + Integer.toHexString(0xAAAAAA + name.hashCode() % 0x555555));
        pcs.firePropertyChange(PROP_CUSTOM_GATES, null, name);
    }

    public Map<String, Integer> getCustomGates() {
        return new HashMap<>(customGates);
    }

    public boolean isCustomGate(String gateName) {
        return customGates.containsKey(gateName);
    }
}

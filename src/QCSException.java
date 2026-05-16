
/**
 * QCSException is a custom exception class for the Quantum Circuit Simulator application.
 * <p>
 * It is used to handle application-specific error messages in a clearer and more structured way.
 * This class extends {@link java.lang.Exception} and allows passing custom error messages.
 * 
 * @version 1.0
 * @since Summer 2025
 */
public class QCSException extends Exception {
	

    /**
     * Constructs a new QCSException with the specified error message.
     *
     * @param message the detail message explaining the exception reason
     */
    public QCSException(String message) {
        super(message);
    }
}
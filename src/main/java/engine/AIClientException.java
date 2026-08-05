package engine;

/**
 * Thrown when a request to the NVIDIA NIM API cannot be completed, either
 * because of a network problem, an invalid API key, or an unexpected response
 * from the server.
 */
public final class AIClientException extends Exception {

    /**
     * Creates an exception with the given message.
     *
     * @param message a human-readable description of the failure
     */
    public AIClientException(String message) {
        super(message);
    }

    /**
     * Creates an exception with the given message and cause.
     *
     * @param message a human-readable description of the failure
     * @param cause   the underlying cause
     */
    public AIClientException(String message, Throwable cause) {
        super(message, cause);
    }
}

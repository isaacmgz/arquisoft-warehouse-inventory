package co.edu.udea.arquisoft.inventory.shared.error;

/**
 * Raised when an operation conflicts with the current state of a resource. Mapped to HTTP 409.
 */
public class ResourceConflictException extends RuntimeException {

	public ResourceConflictException(String message) {
		super(message);
	}

}

package co.edu.udea.arquisoft.inventory.shared.error;

/**
 * Raised when creating or updating a resource would violate a uniqueness rule. Mapped to HTTP 409.
 */
public class DuplicateResourceException extends RuntimeException {

	public DuplicateResourceException(String message) {
		super(message);
	}

}

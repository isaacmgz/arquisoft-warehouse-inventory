package co.edu.udea.arquisoft.inventory.shared.error;

/**
 * Raised when a well-formed request breaks a business rule (for example, stock going negative).
 * Mapped to HTTP 422.
 */
public class BusinessRuleViolationException extends RuntimeException {

	public BusinessRuleViolationException(String message) {
		super(message);
	}

}

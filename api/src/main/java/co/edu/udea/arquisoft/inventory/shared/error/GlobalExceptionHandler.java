package co.edu.udea.arquisoft.inventory.shared.error;

import java.net.URI;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.accept.InvalidApiVersionException;
import org.springframework.web.accept.MissingApiVersionException;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import co.edu.udea.arquisoft.inventory.shared.config.ApiVersions;

/**
 * Maps exceptions to RFC 9457 problem details ({@code application/problem+json}).
 * <p>
 * Spring MVC exceptions (malformed JSON, missing parameters, unsupported methods, ...) are handled by
 * {@link ResponseEntityExceptionHandler}; this class adds the domain exceptions and richer validation details.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

	private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

	private static final String PROBLEM_BASE = "https://inventory-api/problems/";

	@ExceptionHandler(ResourceNotFoundException.class)
	ProblemDetail handleNotFound(ResourceNotFoundException ex) {
		return problem(HttpStatus.NOT_FOUND, "not-found", "Resource not found", ex.getMessage());
	}

	@ExceptionHandler(DuplicateResourceException.class)
	ProblemDetail handleDuplicate(DuplicateResourceException ex) {
		return problem(HttpStatus.CONFLICT, "duplicate-resource", "Duplicate resource", ex.getMessage());
	}

	@ExceptionHandler(ResourceConflictException.class)
	ProblemDetail handleConflict(ResourceConflictException ex) {
		return problem(HttpStatus.CONFLICT, "conflict", "Resource conflict", ex.getMessage());
	}

	@ExceptionHandler(BusinessRuleViolationException.class)
	ProblemDetail handleBusinessRule(BusinessRuleViolationException ex) {
		return problem(HttpStatus.UNPROCESSABLE_CONTENT, "business-rule-violation", "Business rule violation",
				ex.getMessage());
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	ProblemDetail handleDataIntegrity(DataIntegrityViolationException ex) {
		log.warn("Data integrity violation: {}", ex.getMostSpecificCause().getMessage());
		return problem(HttpStatus.CONFLICT, "conflict", "Resource conflict",
				"The request conflicts with existing data (duplicate value or referenced resource)");
	}

	@ExceptionHandler(PropertyReferenceException.class)
	ProblemDetail handleInvalidSort(PropertyReferenceException ex) {
		return problem(HttpStatus.BAD_REQUEST, "invalid-sort", "Invalid sort property",
				"Unknown sort property '%s'".formatted(ex.getPropertyName()));
	}

	@ExceptionHandler(MissingApiVersionException.class)
	ProblemDetail handleMissingVersion(MissingApiVersionException ex) {
		ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "missing-api-version", "Missing API version",
				"The '%s' request header is required".formatted(ApiVersions.HEADER));
		problem.setProperty("supportedVersions", List.of(ApiVersions.SUPPORTED));
		return problem;
	}

	@ExceptionHandler(InvalidApiVersionException.class)
	ProblemDetail handleInvalidVersion(InvalidApiVersionException ex) {
		ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "unsupported-api-version", "Unsupported API version",
				"API version '%s' is not supported".formatted(ex.getVersion()));
		problem.setProperty("supportedVersions", List.of(ApiVersions.SUPPORTED));
		return problem;
	}

	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {
		ProblemDetail problem = problem(HttpStatus.BAD_REQUEST, "validation-error", "Validation failed",
				"The request body contains invalid fields");
		List<Map<String, Object>> errors = ex.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(error -> Map.<String, Object>of("field", error.getField(), "message",
					String.valueOf(error.getDefaultMessage())))
			.toList();
		problem.setProperty("errors", errors);
		return ResponseEntity.badRequest().body(problem);
	}

	private static ProblemDetail problem(HttpStatus status, String type, String title, String detail) {
		ProblemDetail problem = ProblemDetail.forStatusAndDetail(status, detail);
		problem.setType(URI.create(PROBLEM_BASE + type));
		problem.setTitle(title);
		return problem;
	}

}

package co.edu.udea.arquisoft.inventory.shared.config;

/**
 * API versioning constants. Clients select a version through the {@value #HEADER} request header.
 */
public final class ApiVersions {

	/** Custom request header carrying the requested API version. Echoed back on every versioned response. */
	public static final String HEADER = "X-API-Version";

	/** Baseline mapping: served for version 1 and every later supported version. */
	public static final String V1_AND_LATER = "1+";

	/** Mapping served only for version 1. */
	public static final String V1 = "1";

	/** Mapping served only for version 2. */
	public static final String V2 = "2";

	/** All versions this API accepts. */
	public static final String[] SUPPORTED = { "1", "2" };

	private ApiVersions() {
	}

}

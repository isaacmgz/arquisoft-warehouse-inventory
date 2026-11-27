package co.edu.udea.arquisoft.inventory.shared.config;

/**
 * Names of the application caches (Redis in production, in-memory in tests).
 */
public final class CacheNames {

	/** Single warehouse lookups, keyed by warehouse id. */
	public static final String WAREHOUSES = "warehouses";

	/** Single product lookups, keyed by product id. */
	public static final String PRODUCTS = "products";

	/** Inventory pages, keyed by warehouse id, page, size and sort. */
	public static final String INVENTORY = "inventory";

	/** Inventory summaries (API v2), keyed by warehouse id. */
	public static final String INVENTORY_SUMMARY = "inventory-summary";

	private CacheNames() {
	}

}

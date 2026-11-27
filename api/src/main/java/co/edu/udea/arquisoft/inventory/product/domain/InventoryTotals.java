package co.edu.udea.arquisoft.inventory.product.domain;

import java.math.BigDecimal;

/**
 * Aggregated stock figures of one warehouse, computed by the database.
 */
public record InventoryTotals(long totalProducts, long totalUnits, BigDecimal totalInventoryValue) {

	public InventoryTotals(Long totalProducts, Long totalUnits, BigDecimal totalInventoryValue) {
		this(totalProducts == null ? 0 : totalProducts, totalUnits == null ? 0 : totalUnits,
				totalInventoryValue == null ? BigDecimal.ZERO : totalInventoryValue);
	}

}

package co.edu.udea.arquisoft.inventory.product.application;

import java.math.BigDecimal;

import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseView;

/**
 * Aggregated inventory figures of a warehouse (API version 2 only).
 * @param warehouse the warehouse the figures belong to
 * @param totalProducts number of distinct products (SKUs) in the warehouse
 * @param totalUnits sum of the stock of every product
 * @param totalInventoryValue sum of {@code unitPrice * stockQuantity}
 */
public record InventorySummary(WarehouseView warehouse, long totalProducts, long totalUnits,
		BigDecimal totalInventoryValue) {
}

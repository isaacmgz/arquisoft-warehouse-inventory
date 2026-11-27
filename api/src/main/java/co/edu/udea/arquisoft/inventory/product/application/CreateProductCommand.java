package co.edu.udea.arquisoft.inventory.product.application;

import java.math.BigDecimal;

public record CreateProductCommand(Long warehouseId, String sku, String name, String description, String category,
		BigDecimal unitPrice, int initialStock) {
}

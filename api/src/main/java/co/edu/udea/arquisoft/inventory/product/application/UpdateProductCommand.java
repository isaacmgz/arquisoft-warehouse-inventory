package co.edu.udea.arquisoft.inventory.product.application;

import java.math.BigDecimal;

public record UpdateProductCommand(String sku, String name, String description, String category,
		BigDecimal unitPrice) {
}

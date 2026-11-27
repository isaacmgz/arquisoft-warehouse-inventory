package co.edu.udea.arquisoft.inventory.product.application;

import java.math.BigDecimal;
import java.time.Instant;

import org.springframework.hateoas.server.core.Relation;

import co.edu.udea.arquisoft.inventory.product.domain.Product;

/**
 * Read model of a product. Immutable and JSON-serializable so it can be cached in Redis.
 */
@Relation(itemRelation = "product", collectionRelation = "products")
public record ProductView(Long id, String sku, String name, String description, String category,
		BigDecimal unitPrice, int stockQuantity, Long warehouseId, String warehouseCode, Instant createdAt,
		Instant updatedAt) {

	public static ProductView from(Product product) {
		return new ProductView(product.getId(), product.getSku(), product.getName(), product.getDescription(),
				product.getCategory(), product.getUnitPrice(), product.getStockQuantity(),
				product.getWarehouse().getId(), product.getWarehouse().getCode(), product.getCreatedAt(),
				product.getUpdatedAt());
	}

}

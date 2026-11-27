package co.edu.udea.arquisoft.inventory.warehouse.application;

import java.time.Instant;

import org.springframework.hateoas.server.core.Relation;

import co.edu.udea.arquisoft.inventory.warehouse.domain.Warehouse;

/**
 * Read model of a warehouse. Immutable and JSON-serializable so it can be cached in Redis.
 */
@Relation(itemRelation = "warehouse", collectionRelation = "warehouses")
public record WarehouseView(Long id, String code, String name, String city, String address, Instant createdAt,
		Instant updatedAt) {

	public static WarehouseView from(Warehouse warehouse) {
		return new WarehouseView(warehouse.getId(), warehouse.getCode(), warehouse.getName(), warehouse.getCity(),
				warehouse.getAddress(), warehouse.getCreatedAt(), warehouse.getUpdatedAt());
	}

}

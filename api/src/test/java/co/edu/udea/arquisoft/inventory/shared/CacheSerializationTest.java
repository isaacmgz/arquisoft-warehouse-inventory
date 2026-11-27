package co.edu.udea.arquisoft.inventory.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;

import co.edu.udea.arquisoft.inventory.product.application.InventoryPage;
import co.edu.udea.arquisoft.inventory.product.application.InventorySummary;
import co.edu.udea.arquisoft.inventory.product.application.ProductView;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseView;
import tools.jackson.databind.json.JsonMapper;

/**
 * Verifies that every cached read model survives a JSON round trip with the Jackson 3 serializer used for Redis.
 */
class CacheSerializationTest {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	private final Instant now = Instant.now().truncatedTo(ChronoUnit.MILLIS);

	private final WarehouseView warehouse = new WarehouseView(1L, "MED-01", "Medellin", "Medellin", "Calle 1", now,
			now);

	private final ProductView product = new ProductView(10L, "LAP-001", "Laptop", "desc", "Electronics",
			new BigDecimal("3200000.00"), 25, 1L, "MED-01", now, now);

	@Test
	void inventoryPageRoundTrip() {
		InventoryPage page = new InventoryPage(1L, List.of(product), 0, 10, 1);
		assertThat(roundTrip(page, InventoryPage.class)).isEqualTo(page);
	}

	@Test
	void inventorySummaryRoundTrip() {
		InventorySummary summary = new InventorySummary(warehouse, 4, 280, new BigDecimal("145300000.00"));
		assertThat(roundTrip(summary, InventorySummary.class)).isEqualTo(summary);
	}

	@Test
	void singleViewsRoundTrip() {
		assertThat(roundTrip(product, ProductView.class)).isEqualTo(product);
		assertThat(roundTrip(warehouse, WarehouseView.class)).isEqualTo(warehouse);
	}

	private <T> T roundTrip(T value, Class<T> type) {
		JacksonJsonRedisSerializer<T> serializer = new JacksonJsonRedisSerializer<>(jsonMapper, type);
		return serializer.deserialize(serializer.serialize(value));
	}

}

package co.edu.udea.arquisoft.inventory.shared;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.test.context.ActiveProfiles;

import co.edu.udea.arquisoft.inventory.shared.config.CacheNames;

/**
 * Checks the production Redis cache wiring (no Redis server needed: connections are opened lazily).
 */
@SpringBootTest(properties = { "spring.cache.type=redis", "spring.autoconfigure.exclude=", "inventory.cache.ttl=7m" })
@ActiveProfiles("test")
class RedisCacheConfigurationTest {

	@Autowired
	private CacheManager cacheManager;

	@Test
	void redisCacheManagerUsesConfiguredCachesAndTtl() {
		assertThat(cacheManager).isInstanceOf(RedisCacheManager.class);
		RedisCacheManager redisCacheManager = (RedisCacheManager) cacheManager;

		assertThat(redisCacheManager.getCacheNames()).contains(CacheNames.WAREHOUSES, CacheNames.PRODUCTS,
				CacheNames.INVENTORY, CacheNames.INVENTORY_SUMMARY);
		RedisCacheConfiguration inventory = redisCacheManager.getCacheConfigurations().get(CacheNames.INVENTORY);
		assertThat(inventory.getTtlFunction().getTimeToLive(null, null)).isEqualTo(Duration.ofMinutes(7));
		assertThat(inventory.getAllowCacheNullValues()).isFalse();
	}

}

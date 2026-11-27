package co.edu.udea.arquisoft.inventory.shared.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.cache.autoconfigure.RedisCacheManagerBuilderCustomizer;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.interceptor.CacheErrorHandler;
import org.springframework.cache.interceptor.LoggingCacheErrorHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.JacksonJsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import co.edu.udea.arquisoft.inventory.product.application.InventoryPage;
import co.edu.udea.arquisoft.inventory.product.application.InventorySummary;
import co.edu.udea.arquisoft.inventory.product.application.ProductView;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseView;
import tools.jackson.databind.json.JsonMapper;

/**
 * Cache configuration.
 * <p>
 * In production the cache provider is Redis ({@code spring.cache.type=redis}). Each cache stores one concrete,
 * immutable record type serialized as plain JSON with a Jackson 3 typed serializer, so no polymorphic type
 * information is written to Redis. Cache hits, misses and puts are published as Micrometer metrics
 * ({@code cache.gets}, {@code cache.puts}, ...) because Redis cache statistics are enabled.
 * <p>
 * Cache failures (for example Redis being unavailable) are logged and the request falls back to the database
 * instead of failing.
 */
@Configuration(proxyBeanMethods = false)
@EnableCaching
public class CacheConfig implements CachingConfigurer {

	@Override
	public CacheErrorHandler errorHandler() {
		return new LoggingCacheErrorHandler(CacheConfig.class.getName(), false);
	}

	@Configuration(proxyBeanMethods = false)
	@ConditionalOnClass(RedisCacheConfiguration.class)
	static class RedisCacheSerializationConfig {

		@Bean
		RedisCacheManagerBuilderCustomizer inventoryRedisCaches(JsonMapper jsonMapper,
				@Value("${inventory.cache.ttl:10m}") Duration ttl) {
			return builder -> builder
				.withCacheConfiguration(CacheNames.WAREHOUSES, typed(jsonMapper, WarehouseView.class, ttl))
				.withCacheConfiguration(CacheNames.PRODUCTS, typed(jsonMapper, ProductView.class, ttl))
				.withCacheConfiguration(CacheNames.INVENTORY, typed(jsonMapper, InventoryPage.class, ttl))
				.withCacheConfiguration(CacheNames.INVENTORY_SUMMARY, typed(jsonMapper, InventorySummary.class, ttl));
		}

		private static RedisCacheConfiguration typed(JsonMapper jsonMapper, Class<?> type, Duration ttl) {
			return RedisCacheConfiguration.defaultCacheConfig()
				.entryTtl(ttl)
				.disableCachingNullValues()
				.prefixCacheNameWith("inventory-api:")
				.serializeKeysWith(SerializationPair.fromSerializer(new StringRedisSerializer()))
				.serializeValuesWith(SerializationPair.fromSerializer(new JacksonJsonRedisSerializer<>(jsonMapper, type)));
		}

	}

}

package co.edu.udea.arquisoft.inventory.product.domain;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {

	@EntityGraph(attributePaths = "warehouse")
	Page<Product> findByWarehouseId(Long warehouseId, Pageable pageable);

	@EntityGraph(attributePaths = "warehouse")
	Optional<Product> findWithWarehouseById(Long id);

	boolean existsByWarehouseId(Long warehouseId);

	boolean existsByWarehouseIdAndSku(Long warehouseId, String sku);

	boolean existsByWarehouseIdAndSkuAndIdNot(Long warehouseId, String sku, Long id);

	@Query("""
			select new co.edu.udea.arquisoft.inventory.product.domain.InventoryTotals(
			    count(p), sum(p.stockQuantity), sum(p.unitPrice * p.stockQuantity))
			from Product p
			where p.warehouse.id = :warehouseId
			""")
	InventoryTotals computeTotals(@Param("warehouseId") Long warehouseId);

	/**
	 * Atomically adds {@code delta} to the stock only if the result stays non-negative.
	 * @return the number of updated rows (0 when the adjustment would make the stock negative)
	 */
	@Modifying(clearAutomatically = true, flushAutomatically = true)
	@Query("""
			update Product p
			set p.stockQuantity = p.stockQuantity + :delta, p.updatedAt = :now
			where p.id = :id and p.stockQuantity + :delta >= 0
			""")
	int adjustStock(@Param("id") Long id, @Param("delta") int delta, @Param("now") Instant now);

}

package co.edu.udea.arquisoft.inventory.product.application;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

/**
 * Cache-friendly page of a warehouse inventory: plain content plus page metadata. Spring's {@link Page} is
 * rebuilt from it after the cache, so HATEOAS links are never cached.
 */
public record InventoryPage(Long warehouseId, List<ProductView> content, int pageNumber, int pageSize,
		long totalElements) {

	public static InventoryPage from(Long warehouseId, Page<ProductView> page) {
		return new InventoryPage(warehouseId, List.copyOf(page.getContent()), page.getNumber(), page.getSize(),
				page.getTotalElements());
	}

	public Page<ProductView> toPage(Pageable pageable) {
		return new PageImpl<>(content, pageable, totalElements);
	}

}

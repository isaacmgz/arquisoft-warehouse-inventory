package co.edu.udea.arquisoft.inventory.warehouse.application;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.udea.arquisoft.inventory.product.domain.ProductRepository;
import co.edu.udea.arquisoft.inventory.shared.config.CacheNames;
import co.edu.udea.arquisoft.inventory.shared.error.DuplicateResourceException;
import co.edu.udea.arquisoft.inventory.shared.error.ResourceConflictException;
import co.edu.udea.arquisoft.inventory.shared.error.ResourceNotFoundException;
import co.edu.udea.arquisoft.inventory.warehouse.domain.Warehouse;
import co.edu.udea.arquisoft.inventory.warehouse.domain.WarehouseRepository;

/**
 * Use cases for managing warehouses.
 */
@Service
@Transactional(readOnly = true)
public class WarehouseService {

	private static final String RESOURCE = "Warehouse";

	private final WarehouseRepository warehouseRepository;

	private final ProductRepository productRepository;

	public WarehouseService(WarehouseRepository warehouseRepository, ProductRepository productRepository) {
		this.warehouseRepository = warehouseRepository;
		this.productRepository = productRepository;
	}

	public Page<WarehouseView> findAll(Pageable pageable) {
		return warehouseRepository.findAll(pageable).map(WarehouseView::from);
	}

	@Cacheable(cacheNames = CacheNames.WAREHOUSES, key = "#id")
	public WarehouseView findById(Long id) {
		return WarehouseView.from(getWarehouse(id));
	}

	@Transactional
	public WarehouseView create(WarehouseCommand command) {
		if (warehouseRepository.existsByCode(command.code())) {
			throw duplicateCode(command.code());
		}
		Warehouse warehouse = new Warehouse(command.code(), command.name(), command.city(), command.address());
		return WarehouseView.from(warehouseRepository.saveAndFlush(warehouse));
	}

	/**
	 * Replaces a warehouse. Product read models and inventory summaries embed warehouse data, so they are evicted
	 * as well.
	 */
	@Transactional
	@Caching(evict = { @CacheEvict(cacheNames = CacheNames.WAREHOUSES, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.INVENTORY_SUMMARY, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.PRODUCTS, allEntries = true),
			@CacheEvict(cacheNames = CacheNames.INVENTORY, allEntries = true) })
	public WarehouseView update(Long id, WarehouseCommand command) {
		Warehouse warehouse = getWarehouse(id);
		if (warehouseRepository.existsByCodeAndIdNot(command.code(), id)) {
			throw duplicateCode(command.code());
		}
		warehouse.update(command.code(), command.name(), command.city(), command.address());
		return WarehouseView.from(warehouseRepository.saveAndFlush(warehouse));
	}

	@Transactional
	@Caching(evict = { @CacheEvict(cacheNames = CacheNames.WAREHOUSES, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.INVENTORY_SUMMARY, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.INVENTORY, allEntries = true) })
	public void delete(Long id) {
		Warehouse warehouse = getWarehouse(id);
		if (productRepository.existsByWarehouseId(id)) {
			throw new ResourceConflictException(
					"Warehouse %s still has products; move or delete them first".formatted(warehouse.getCode()));
		}
		warehouseRepository.delete(warehouse);
	}

	private Warehouse getWarehouse(Long id) {
		return warehouseRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException(RESOURCE, id));
	}

	private static DuplicateResourceException duplicateCode(String code) {
		return new DuplicateResourceException("A warehouse with code '%s' already exists".formatted(code));
	}

}

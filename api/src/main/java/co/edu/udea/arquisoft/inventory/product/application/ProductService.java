package co.edu.udea.arquisoft.inventory.product.application;

import java.time.Instant;

import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.edu.udea.arquisoft.inventory.product.domain.InventoryTotals;
import co.edu.udea.arquisoft.inventory.product.domain.Product;
import co.edu.udea.arquisoft.inventory.product.domain.ProductRepository;
import co.edu.udea.arquisoft.inventory.shared.config.CacheNames;
import co.edu.udea.arquisoft.inventory.shared.error.BusinessRuleViolationException;
import co.edu.udea.arquisoft.inventory.shared.error.DuplicateResourceException;
import co.edu.udea.arquisoft.inventory.shared.error.ResourceNotFoundException;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseView;
import co.edu.udea.arquisoft.inventory.warehouse.domain.Warehouse;
import co.edu.udea.arquisoft.inventory.warehouse.domain.WarehouseRepository;

/**
 * Use cases for products and warehouse inventory.
 * <p>
 * Read models are cached; every write evicts the single product entry, every cached inventory page and the
 * affected inventory summaries.
 */
@Service
@Transactional(readOnly = true)
public class ProductService {

	private static final String PRODUCT = "Product";

	private static final String WAREHOUSE = "Warehouse";

	private final ProductRepository productRepository;

	private final WarehouseRepository warehouseRepository;

	public ProductService(ProductRepository productRepository, WarehouseRepository warehouseRepository) {
		this.productRepository = productRepository;
		this.warehouseRepository = warehouseRepository;
	}

	@Cacheable(cacheNames = CacheNames.INVENTORY,
			key = "#warehouseId + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort")
	public InventoryPage getInventory(Long warehouseId, Pageable pageable) {
		requireWarehouseExists(warehouseId);
		return InventoryPage.from(warehouseId,
				productRepository.findByWarehouseId(warehouseId, pageable).map(ProductView::from));
	}

	@Cacheable(cacheNames = CacheNames.INVENTORY_SUMMARY, key = "#warehouseId")
	public InventorySummary getInventorySummary(Long warehouseId) {
		Warehouse warehouse = warehouseRepository.findById(warehouseId)
			.orElseThrow(() -> new ResourceNotFoundException(WAREHOUSE, warehouseId));
		InventoryTotals totals = productRepository.computeTotals(warehouseId);
		return new InventorySummary(WarehouseView.from(warehouse), totals.totalProducts(), totals.totalUnits(),
				totals.totalInventoryValue());
	}

	@Cacheable(cacheNames = CacheNames.PRODUCTS, key = "#id")
	public ProductView findById(Long id) {
		return ProductView.from(getProduct(id));
	}

	@Transactional
	@Caching(evict = { @CacheEvict(cacheNames = CacheNames.INVENTORY, allEntries = true),
			@CacheEvict(cacheNames = CacheNames.INVENTORY_SUMMARY, key = "#command.warehouseId") })
	public ProductView create(CreateProductCommand command) {
		Warehouse warehouse = warehouseRepository.findById(command.warehouseId())
			.orElseThrow(() -> new ResourceNotFoundException(WAREHOUSE, command.warehouseId()));
		if (productRepository.existsByWarehouseIdAndSku(warehouse.getId(), command.sku())) {
			throw duplicateSku(command.sku(), warehouse.getCode());
		}
		Product product = new Product(warehouse, command.sku(), command.name(), command.description(),
				command.category(), command.unitPrice(), command.initialStock());
		return ProductView.from(productRepository.saveAndFlush(product));
	}

	@Transactional
	@Caching(evict = { @CacheEvict(cacheNames = CacheNames.PRODUCTS, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.INVENTORY, allEntries = true),
			@CacheEvict(cacheNames = CacheNames.INVENTORY_SUMMARY, allEntries = true) })
	public ProductView update(Long id, UpdateProductCommand command) {
		Product product = getProduct(id);
		Warehouse warehouse = product.getWarehouse();
		if (productRepository.existsByWarehouseIdAndSkuAndIdNot(warehouse.getId(), command.sku(), id)) {
			throw duplicateSku(command.sku(), warehouse.getCode());
		}
		product.updateDetails(command.sku(), command.name(), command.description(), command.category(),
				command.unitPrice());
		return ProductView.from(productRepository.saveAndFlush(product));
	}

	/**
	 * Adjusts the stock by a signed delta: positive values add units (goods received), negative values remove
	 * units (goods dispatched). The stock can never become negative.
	 * @throws BusinessRuleViolationException when the adjustment would leave a negative stock
	 */
	@Transactional
	@Caching(evict = { @CacheEvict(cacheNames = CacheNames.PRODUCTS, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.INVENTORY, allEntries = true),
			@CacheEvict(cacheNames = CacheNames.INVENTORY_SUMMARY, allEntries = true) })
	public ProductView adjustStock(Long id, int delta) {
		Product product = getProduct(id);
		if (!product.canAdjustStock(delta)) {
			throw insufficientStock(product.getStockQuantity(), delta);
		}
		// Conditional update guards against concurrent adjustments racing past the check above.
		if (productRepository.adjustStock(id, delta, Instant.now()) == 0) {
			throw insufficientStock(product.getStockQuantity(), delta);
		}
		return ProductView.from(getProduct(id));
	}

	@Transactional
	@Caching(evict = { @CacheEvict(cacheNames = CacheNames.PRODUCTS, key = "#id"),
			@CacheEvict(cacheNames = CacheNames.INVENTORY, allEntries = true),
			@CacheEvict(cacheNames = CacheNames.INVENTORY_SUMMARY, allEntries = true) })
	public void delete(Long id) {
		productRepository.delete(getProduct(id));
	}

	private Product getProduct(Long id) {
		return productRepository.findWithWarehouseById(id).orElseThrow(() -> new ResourceNotFoundException(PRODUCT, id));
	}

	private void requireWarehouseExists(Long warehouseId) {
		if (!warehouseRepository.existsById(warehouseId)) {
			throw new ResourceNotFoundException(WAREHOUSE, warehouseId);
		}
	}

	private static DuplicateResourceException duplicateSku(String sku, String warehouseCode) {
		return new DuplicateResourceException(
				"A product with SKU '%s' already exists in warehouse %s".formatted(sku, warehouseCode));
	}

	private static BusinessRuleViolationException insufficientStock(int current, int delta) {
		return new BusinessRuleViolationException(
				"Insufficient stock: current stock is %d, adjustment of %d would make it negative".formatted(current,
						delta));
	}

}

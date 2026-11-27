package co.edu.udea.arquisoft.inventory.product;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.util.ReflectionTestUtils;

import co.edu.udea.arquisoft.inventory.product.application.CreateProductCommand;
import co.edu.udea.arquisoft.inventory.product.application.ProductService;
import co.edu.udea.arquisoft.inventory.product.application.ProductView;
import co.edu.udea.arquisoft.inventory.product.domain.Product;
import co.edu.udea.arquisoft.inventory.product.domain.ProductRepository;
import co.edu.udea.arquisoft.inventory.shared.error.BusinessRuleViolationException;
import co.edu.udea.arquisoft.inventory.shared.error.DuplicateResourceException;
import co.edu.udea.arquisoft.inventory.shared.error.ResourceNotFoundException;
import co.edu.udea.arquisoft.inventory.warehouse.domain.Warehouse;
import co.edu.udea.arquisoft.inventory.warehouse.domain.WarehouseRepository;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

	@Mock
	private ProductRepository productRepository;

	@Mock
	private WarehouseRepository warehouseRepository;

	private ProductService productService;

	private Warehouse warehouse;

	@BeforeEach
	void setUp() {
		productService = new ProductService(productRepository, warehouseRepository);
		warehouse = new Warehouse("MED-01", "Medellin", "Medellin", "Calle 1");
		ReflectionTestUtils.setField(warehouse, "id", 1L);
	}

	@Test
	void createRejectsDuplicateSkuInSameWarehouse() {
		given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
		given(productRepository.existsByWarehouseIdAndSku(1L, "LAP-001")).willReturn(true);

		assertThatThrownBy(() -> productService.create(command("LAP-001", 5)))
			.isInstanceOf(DuplicateResourceException.class)
			.hasMessageContaining("LAP-001");
		verify(productRepository, never()).saveAndFlush(any());
	}

	@Test
	void createFailsWhenWarehouseDoesNotExist() {
		given(warehouseRepository.findById(1L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> productService.create(command("LAP-001", 5)))
			.isInstanceOf(ResourceNotFoundException.class);
	}

	@Test
	void createSetsStockFromInitialStock() {
		given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
		given(productRepository.saveAndFlush(any(Product.class))).willAnswer(invocation -> invocation.getArgument(0));

		ProductView created = productService.create(command("NEW-001", 7));

		assertThat(created.stockQuantity()).isEqualTo(7);
		assertThat(created.warehouseCode()).isEqualTo("MED-01");
	}

	@Test
	void adjustStockRejectsAdjustmentThatWouldMakeStockNegative() {
		Product product = product(3);
		given(productRepository.findWithWarehouseById(10L)).willReturn(Optional.of(product));

		assertThatThrownBy(() -> productService.adjustStock(10L, -4))
			.isInstanceOf(BusinessRuleViolationException.class)
			.hasMessageContaining("Insufficient stock");
		verify(productRepository, never()).adjustStock(anyLong(), anyInt(), any());
	}

	@Test
	void adjustStockFailsWhenConcurrentUpdateLeftNotEnoughStock() {
		given(productRepository.findWithWarehouseById(10L)).willReturn(Optional.of(product(3)));
		given(productRepository.adjustStock(eq(10L), eq(-3), any())).willReturn(0);

		assertThatThrownBy(() -> productService.adjustStock(10L, -3))
			.isInstanceOf(BusinessRuleViolationException.class);
	}

	@Test
	void adjustStockAppliesValidDelta() {
		given(productRepository.findWithWarehouseById(10L)).willReturn(Optional.of(product(3)),
				Optional.of(product(1)));
		given(productRepository.adjustStock(eq(10L), eq(-2), any())).willReturn(1);

		assertThat(productService.adjustStock(10L, -2).stockQuantity()).isEqualTo(1);
	}

	@Test
	void inventoryOfUnknownWarehouseIsNotFound() {
		given(warehouseRepository.existsById(99L)).willReturn(false);

		assertThatThrownBy(() -> productService.getInventory(99L, PageRequest.of(0, 10)))
			.isInstanceOf(ResourceNotFoundException.class);
	}

	private CreateProductCommand command(String sku, int initialStock) {
		return new CreateProductCommand(1L, sku, "Laptop", "desc", "Electronics", new BigDecimal("10.00"),
				initialStock);
	}

	private Product product(int stock) {
		Product product = new Product(warehouse, "LAP-001", "Laptop", "desc", "Electronics", new BigDecimal("10.00"),
				stock);
		ReflectionTestUtils.setField(product, "id", 10L);
		return product;
	}

}

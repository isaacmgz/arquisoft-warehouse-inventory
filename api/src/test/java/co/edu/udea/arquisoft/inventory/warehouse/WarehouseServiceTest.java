package co.edu.udea.arquisoft.inventory.warehouse;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import co.edu.udea.arquisoft.inventory.product.domain.ProductRepository;
import co.edu.udea.arquisoft.inventory.shared.error.DuplicateResourceException;
import co.edu.udea.arquisoft.inventory.shared.error.ResourceConflictException;
import co.edu.udea.arquisoft.inventory.shared.error.ResourceNotFoundException;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseCommand;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseService;
import co.edu.udea.arquisoft.inventory.warehouse.domain.Warehouse;
import co.edu.udea.arquisoft.inventory.warehouse.domain.WarehouseRepository;

@ExtendWith(MockitoExtension.class)
class WarehouseServiceTest {

	@Mock
	private WarehouseRepository warehouseRepository;

	@Mock
	private ProductRepository productRepository;

	private WarehouseService warehouseService;

	@BeforeEach
	void setUp() {
		warehouseService = new WarehouseService(warehouseRepository, productRepository);
	}

	@Test
	void createRejectsDuplicateCode() {
		given(warehouseRepository.existsByCode("MED-01")).willReturn(true);

		assertThatThrownBy(() -> warehouseService.create(new WarehouseCommand("MED-01", "n", "c", "a")))
			.isInstanceOf(DuplicateResourceException.class);
		verify(warehouseRepository, never()).saveAndFlush(any());
	}

	@Test
	void updateRejectsCodeUsedByAnotherWarehouse() {
		given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse(1L)));
		given(warehouseRepository.existsByCodeAndIdNot("BOG-01", 1L)).willReturn(true);

		assertThatThrownBy(() -> warehouseService.update(1L, new WarehouseCommand("BOG-01", "n", "c", "a")))
			.isInstanceOf(DuplicateResourceException.class);
	}

	@Test
	void deleteRejectsWarehouseThatStillHasProducts() {
		given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse(1L)));
		given(productRepository.existsByWarehouseId(1L)).willReturn(true);

		assertThatThrownBy(() -> warehouseService.delete(1L)).isInstanceOf(ResourceConflictException.class);
		verify(warehouseRepository, never()).delete(any());
	}

	@Test
	void deleteRemovesEmptyWarehouse() {
		Warehouse warehouse = warehouse(1L);
		given(warehouseRepository.findById(1L)).willReturn(Optional.of(warehouse));
		given(productRepository.existsByWarehouseId(1L)).willReturn(false);

		warehouseService.delete(1L);

		verify(warehouseRepository).delete(warehouse);
	}

	@Test
	void findByIdOfUnknownWarehouseIsNotFound() {
		given(warehouseRepository.findById(42L)).willReturn(Optional.empty());

		assertThatThrownBy(() -> warehouseService.findById(42L)).isInstanceOf(ResourceNotFoundException.class);
	}

	private static Warehouse warehouse(Long id) {
		Warehouse warehouse = new Warehouse("MED-01", "Medellin", "Medellin", "Calle 1");
		ReflectionTestUtils.setField(warehouse, "id", id);
		return warehouse;
	}

}

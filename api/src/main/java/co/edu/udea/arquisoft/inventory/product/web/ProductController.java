package co.edu.udea.arquisoft.inventory.product.web;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.edu.udea.arquisoft.inventory.product.application.ProductService;
import co.edu.udea.arquisoft.inventory.product.application.ProductView;
import co.edu.udea.arquisoft.inventory.shared.config.ApiVersions;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/products")
@Tag(name = "Products", description = "Products and warehouse inventory")
public class ProductController {

	private final ProductService productService;

	private final ProductModelAssembler assembler;

	private final PagedResourcesAssembler<ProductView> pagedAssembler;

	public ProductController(ProductService productService, ProductModelAssembler assembler,
			PagedResourcesAssembler<ProductView> pagedAssembler) {
		this.productService = productService;
		this.assembler = assembler;
		this.pagedAssembler = pagedAssembler;
	}

	@GetMapping(version = ApiVersions.V1)
	@Operation(summary = "Warehouse inventory",
			description = "Paged list of the products of a warehouse. Version 1 returns only the paged products; "
					+ "version 2 additionally returns a `summary` object (warehouse, totalProducts, totalUnits, "
					+ "totalInventoryValue). Responds 404 if the warehouse does not exist.")
	public PagedModel<EntityModel<ProductView>> getInventory(
			@Parameter(description = "Warehouse whose inventory is requested") @RequestParam Long warehouseId,
			@ParameterObject @PageableDefault(size = 10, sort = "name") Pageable pageable) {
		return inventoryPage(warehouseId, pageable);
	}

	@GetMapping(version = ApiVersions.V2)
	@Operation(summary = "Warehouse inventory with summary",
			description = "Paged list of the products of a warehouse plus an inventory summary "
					+ "(warehouse, totalProducts, totalUnits, totalInventoryValue).")
	public InventoryModel getInventoryWithSummary(
			@Parameter(description = "Warehouse whose inventory is requested") @RequestParam Long warehouseId,
			@ParameterObject @PageableDefault(size = 10, sort = "name") Pageable pageable) {
		PagedModel<EntityModel<ProductView>> products = inventoryPage(warehouseId, pageable);
		return new InventoryModel(products, productService.getInventorySummary(warehouseId));
	}

	@GetMapping(path = "/{id}", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Get a product by id")
	public EntityModel<ProductView> findById(@PathVariable Long id) {
		return assembler.toModel(productService.findById(id));
	}

	@PostMapping(version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Register a product in a warehouse")
	public ResponseEntity<EntityModel<ProductView>> create(@Valid @RequestBody ProductRequest request) {
		EntityModel<ProductView> model = assembler.toModel(productService.create(request.toCommand()));
		return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
	}

	@PutMapping(path = "/{id}", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Replace the descriptive data of a product",
			description = "The warehouse and the stock are not modified; use PATCH /api/products/{id}/stock for stock.")
	public EntityModel<ProductView> update(@PathVariable Long id, @Valid @RequestBody ProductUpdateRequest request) {
		return assembler.toModel(productService.update(id, request.toCommand()));
	}

	@PatchMapping(path = "/{id}/stock", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Adjust the stock of a product",
			description = "Applies a signed delta: positive quantities add units, negative quantities remove units. "
					+ "Responds 422 when the resulting stock would be negative.")
	public EntityModel<ProductView> adjustStock(@PathVariable Long id,
			@Valid @RequestBody StockAdjustmentRequest request) {
		return assembler.toModel(productService.adjustStock(id, request.quantity()));
	}

	@DeleteMapping(path = "/{id}", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Delete a product")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		productService.delete(id);
		return ResponseEntity.noContent().build();
	}

	private PagedModel<EntityModel<ProductView>> inventoryPage(Long warehouseId, Pageable pageable) {
		return pagedAssembler.toModel(productService.getInventory(warehouseId, pageable).toPage(pageable), assembler);
	}

}

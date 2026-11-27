package co.edu.udea.arquisoft.inventory.warehouse.web;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.PagedResourcesAssembler;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.PagedModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import co.edu.udea.arquisoft.inventory.shared.config.ApiVersions;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseService;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseView;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/warehouses")
@Tag(name = "Warehouses", description = "Warehouse (branch) management")
public class WarehouseController {

	private final WarehouseService warehouseService;

	private final WarehouseModelAssembler assembler;

	private final PagedResourcesAssembler<WarehouseView> pagedAssembler;

	public WarehouseController(WarehouseService warehouseService, WarehouseModelAssembler assembler,
			PagedResourcesAssembler<WarehouseView> pagedAssembler) {
		this.warehouseService = warehouseService;
		this.assembler = assembler;
		this.pagedAssembler = pagedAssembler;
	}

	@GetMapping(version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "List warehouses (paged)")
	public PagedModel<EntityModel<WarehouseView>> findAll(@PageableDefault(size = 10, sort = "code") Pageable pageable) {
		return pagedAssembler.toModel(warehouseService.findAll(pageable), assembler);
	}

	@GetMapping(path = "/{id}", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Get a warehouse by id")
	public EntityModel<WarehouseView> findById(@PathVariable Long id) {
		return assembler.toModel(warehouseService.findById(id));
	}

	@PostMapping(version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Create a warehouse")
	public ResponseEntity<EntityModel<WarehouseView>> create(@Valid @RequestBody WarehouseRequest request) {
		EntityModel<WarehouseView> model = assembler.toModel(warehouseService.create(request.toCommand()));
		return ResponseEntity.created(model.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(model);
	}

	@PutMapping(path = "/{id}", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Replace a warehouse")
	public EntityModel<WarehouseView> update(@PathVariable Long id, @Valid @RequestBody WarehouseRequest request) {
		return assembler.toModel(warehouseService.update(id, request.toCommand()));
	}

	@DeleteMapping(path = "/{id}", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "Delete a warehouse", description = "Fails with 409 if the warehouse still has products.")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		warehouseService.delete(id);
		return ResponseEntity.noContent().build();
	}

}

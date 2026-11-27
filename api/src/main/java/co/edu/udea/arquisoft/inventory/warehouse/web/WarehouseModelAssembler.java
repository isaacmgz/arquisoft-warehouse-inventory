package co.edu.udea.arquisoft.inventory.warehouse.web;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import co.edu.udea.arquisoft.inventory.product.web.ProductController;
import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseView;

/**
 * Converts a {@link WarehouseView} into a HAL resource with its navigation links.
 */
@Component
public class WarehouseModelAssembler implements RepresentationModelAssembler<WarehouseView, EntityModel<WarehouseView>> {

	@Override
	public EntityModel<WarehouseView> toModel(WarehouseView warehouse) {
		return EntityModel.of(warehouse,
				linkTo(methodOn(WarehouseController.class).findById(warehouse.id())).withSelfRel(),
				linkTo(methodOn(ProductController.class).getInventory(warehouse.id(), null)).withRel("inventory"),
				linkTo(methodOn(WarehouseController.class).findAll(null)).withRel("warehouses"));
	}

}

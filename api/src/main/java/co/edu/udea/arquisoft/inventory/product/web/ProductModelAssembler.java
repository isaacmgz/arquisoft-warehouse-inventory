package co.edu.udea.arquisoft.inventory.product.web;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.stereotype.Component;

import co.edu.udea.arquisoft.inventory.product.application.ProductView;
import co.edu.udea.arquisoft.inventory.warehouse.web.WarehouseController;

/**
 * Converts a {@link ProductView} into a HAL resource with its navigation links.
 */
@Component
public class ProductModelAssembler implements RepresentationModelAssembler<ProductView, EntityModel<ProductView>> {

	@Override
	public EntityModel<ProductView> toModel(ProductView product) {
		return EntityModel.of(product,
				linkTo(methodOn(ProductController.class).findById(product.id())).withSelfRel(),
				linkTo(methodOn(WarehouseController.class).findById(product.warehouseId())).withRel("warehouse"),
				linkTo(methodOn(ProductController.class).getInventory(product.warehouseId(), null))
					.withRel("inventory"),
				linkTo(methodOn(ProductController.class).adjustStock(product.id(), null)).withRel("update-stock"));
	}

}

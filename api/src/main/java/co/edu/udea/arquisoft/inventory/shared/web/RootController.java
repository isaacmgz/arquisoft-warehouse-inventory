package co.edu.udea.arquisoft.inventory.shared.web;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

import org.springframework.hateoas.Link;
import org.springframework.hateoas.RepresentationModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import co.edu.udea.arquisoft.inventory.product.web.ProductController;
import co.edu.udea.arquisoft.inventory.shared.config.ApiVersions;
import co.edu.udea.arquisoft.inventory.warehouse.web.WarehouseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

/**
 * API entry point: lists the main collections so clients can discover the API through hypermedia.
 */
@RestController
@Tag(name = "Root", description = "API entry point")
public class RootController {

	@GetMapping(path = "/api", version = ApiVersions.V1_AND_LATER)
	@Operation(summary = "API entry point with links to the main resources")
	public RepresentationModel<?> root() {
		String base = ServletUriComponentsBuilder.fromCurrentContextPath().toUriString();
		return new RepresentationModel<>()
			.add(linkTo(methodOn(RootController.class).root()).withSelfRel())
			.add(linkTo(methodOn(WarehouseController.class).findAll(null)).withRel("warehouses"))
			.add(linkTo(methodOn(ProductController.class).getInventory(null, null)).withRel("inventory"))
			.add(Link.of(base + "/v3/api-docs", "api-docs"))
			.add(Link.of(base + "/swagger-ui.html", "swagger-ui"));
	}

}

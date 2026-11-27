package co.edu.udea.arquisoft.inventory.product.web;

import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.PagedModel;

import com.fasterxml.jackson.annotation.JsonProperty;

import co.edu.udea.arquisoft.inventory.product.application.InventorySummary;
import co.edu.udea.arquisoft.inventory.product.application.ProductView;

/**
 * Version 2 representation of a warehouse inventory: the paged HAL product collection plus an inventory summary.
 */
public class InventoryModel extends PagedModel<EntityModel<ProductView>> {

	private final InventorySummary summary;

	public InventoryModel(PagedModel<EntityModel<ProductView>> products, InventorySummary summary) {
		super(products.getContent(), products.getMetadata(), products.getLinks());
		this.summary = summary;
	}

	@JsonProperty("summary")
	public InventorySummary getSummary() {
		return summary;
	}

}

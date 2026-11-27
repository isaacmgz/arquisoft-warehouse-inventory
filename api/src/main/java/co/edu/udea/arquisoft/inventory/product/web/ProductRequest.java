package co.edu.udea.arquisoft.inventory.product.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import co.edu.udea.arquisoft.inventory.product.application.CreateProductCommand;

/**
 * Request body used to register a product in a warehouse.
 */
public record ProductRequest(@NotNull @Positive Long warehouseId, @NotBlank @Size(max = 40) String sku,
		@NotBlank @Size(max = 120) String name, @Size(max = 500) String description,
		@NotBlank @Size(max = 60) String category,
		@NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal unitPrice,
		@NotNull @PositiveOrZero Integer initialStock) {

	public CreateProductCommand toCommand() {
		return new CreateProductCommand(warehouseId, sku.trim(), name.trim(), description, category.trim(), unitPrice,
				initialStock);
	}

}

package co.edu.udea.arquisoft.inventory.product.web;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import co.edu.udea.arquisoft.inventory.product.application.UpdateProductCommand;

/**
 * Request body used to replace the descriptive data of a product. The warehouse cannot be changed and the stock is
 * managed exclusively through {@code PATCH /api/products/{id}/stock}.
 */
public record ProductUpdateRequest(@NotBlank @Size(max = 40) String sku, @NotBlank @Size(max = 120) String name,
		@Size(max = 500) String description, @NotBlank @Size(max = 60) String category,
		@NotNull @DecimalMin("0.00") @Digits(integer = 10, fraction = 2) BigDecimal unitPrice) {

	public UpdateProductCommand toCommand() {
		return new UpdateProductCommand(sku.trim(), name.trim(), description, category.trim(), unitPrice);
	}

}

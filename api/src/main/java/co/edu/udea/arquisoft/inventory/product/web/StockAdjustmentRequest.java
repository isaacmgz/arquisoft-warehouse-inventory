package co.edu.udea.arquisoft.inventory.product.web;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * Signed stock adjustment: a positive quantity adds units (goods received), a negative quantity removes units (goods
 * dispatched).
 */
public record StockAdjustmentRequest(@Schema(description = "Signed delta applied to the current stock",
		example = "-5") @NotNull @Min(-1_000_000) @Max(1_000_000) Integer quantity) {
}

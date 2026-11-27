package co.edu.udea.arquisoft.inventory.warehouse.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import co.edu.udea.arquisoft.inventory.warehouse.application.WarehouseCommand;

/**
 * Request body used to create (POST) or fully replace (PUT) a warehouse.
 */
public record WarehouseRequest(
		@NotBlank @Size(max = 20) @Pattern(regexp = "^[A-Z0-9-]+$",
				message = "must contain only uppercase letters, digits and hyphens") String code,
		@NotBlank @Size(max = 120) String name, @NotBlank @Size(max = 80) String city,
		@NotBlank @Size(max = 200) String address) {

	public WarehouseCommand toCommand() {
		return new WarehouseCommand(code.trim(), name.trim(), city.trim(), address.trim());
	}

}

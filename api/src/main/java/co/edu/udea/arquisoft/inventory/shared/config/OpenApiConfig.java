package co.edu.udea.arquisoft.inventory.shared.config;

import java.util.List;

import org.springdoc.core.customizers.OperationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.HeaderParameter;
import io.swagger.v3.oas.models.parameters.Parameter;

/**
 * OpenAPI document metadata. Swagger UI is served at {@code /swagger-ui.html} and the spec at {@code /v3/api-docs}.
 */
@Configuration(proxyBeanMethods = false)
public class OpenApiConfig {

	@Bean
	OpenAPI inventoryOpenApi() {
		return new OpenAPI().info(new Info().title("Warehouse Inventory API")
			.version("v1, v2")
			.contact(new Contact().name("Software Architecture – Team 3, Universidad de Antioquia"))
			.description("""
					RESTful API to manage warehouses and their product inventory.

					* **Versioning**: every `/api/**` request must send the `%s` header (`1` or `2`). \
					A missing or unsupported version is rejected with `400 Bad Request`. Version `2` only changes \
					`GET /api/products?warehouseId=`, adding an inventory summary.
					* **Hypermedia**: responses use HAL (`application/hal+json`).
					* **Errors**: RFC 9457 problem details (`application/problem+json`).
					""".formatted(ApiVersions.HEADER)));
	}

	/**
	 * Documents the {@value ApiVersions#HEADER} header on every API operation as a required parameter listing all
	 * supported versions (springdoc detects Spring API versioning, but only lists the exact mapped versions).
	 */
	@Bean
	OperationCustomizer apiVersionHeaderCustomizer() {
		return (operation, handlerMethod) -> {
			if (operation.getParameters() != null) {
				operation.getParameters().removeIf(parameter -> isVersionHeader(parameter));
			}
			operation.addParametersItem(new HeaderParameter().name(ApiVersions.HEADER)
				.required(true)
				.description("API version. Supported versions: " + String.join(", ", ApiVersions.SUPPORTED))
				.schema(new StringSchema()._enum(List.of(ApiVersions.SUPPORTED)).example(ApiVersions.V1)));
			return operation;
		};
	}

	private static boolean isVersionHeader(Parameter parameter) {
		return "header".equals(parameter.getIn()) && ApiVersions.HEADER.equalsIgnoreCase(parameter.getName());
	}

}

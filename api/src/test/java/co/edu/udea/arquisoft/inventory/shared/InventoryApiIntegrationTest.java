package co.edu.udea.arquisoft.inventory.shared;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.endsWith;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.micrometer.metrics.test.autoconfigure.AutoConfigureMetrics;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.cache.CacheManager;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import co.edu.udea.arquisoft.inventory.shared.config.ApiVersions;

/**
 * End-to-end HTTP tests against an in-memory H2 database seeded by the Flyway migrations
 * (warehouse 1 = MED-01 with 4 products, warehouse 3 = CLO-01).
 */
@SpringBootTest
@AutoConfigureMockMvc
@AutoConfigureMetrics
@ActiveProfiles("test")
@Transactional
class InventoryApiIntegrationTest {

	private static final String NEW_PRODUCT = """
			{"warehouseId": 1, "sku": "TAB-100", "name": "Tablet", "description": "10 inch tablet",
			 "category": "Electronics", "unitPrice": 1200000.00, "initialStock": 5}
			""";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private CacheManager cacheManager;

	@BeforeEach
	void clearCaches() {
		cacheManager.getCacheNames().forEach(name -> cacheManager.getCache(name).clear());
	}

	@Test
	void missingVersionHeaderIsRejected() throws Exception {
		mvc.perform(get("/api/warehouses"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.type", endsWith("missing-api-version")))
			.andExpect(jsonPath("$.supportedVersions", hasSize(2)));
	}

	@Test
	void unsupportedVersionIsRejected() throws Exception {
		mvc.perform(get("/api/warehouses").header(ApiVersions.HEADER, "3"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.type", endsWith("unsupported-api-version")));
	}

	@Test
	void inventoryV1ReturnsPagedHalWithoutSummary() throws Exception {
		mvc.perform(v1(get("/api/products").param("warehouseId", "1").param("size", "2")))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaTypes.HAL_JSON))
			.andExpect(header().string(ApiVersions.HEADER, "1"))
			.andExpect(jsonPath("$._embedded.products", hasSize(2)))
			.andExpect(jsonPath("$._embedded.products[0]._links.self.href").exists())
			.andExpect(jsonPath("$._embedded.products[0]._links.warehouse.href").exists())
			.andExpect(jsonPath("$._embedded.products[0]._links.update-stock.href").exists())
			.andExpect(jsonPath("$._links.self.href").exists())
			.andExpect(jsonPath("$._links.next.href").exists())
			.andExpect(jsonPath("$._links.last.href").exists())
			.andExpect(jsonPath("$.page.totalElements").value(4))
			.andExpect(jsonPath("$.page.totalPages").value(2))
			.andExpect(jsonPath("$.summary").doesNotExist());
	}

	@Test
	void inventoryV2AddsSummary() throws Exception {
		mvc.perform(v2(get("/api/products").param("warehouseId", "1")))
			.andExpect(status().isOk())
			.andExpect(header().string(ApiVersions.HEADER, "2"))
			.andExpect(jsonPath("$._embedded.products", hasSize(4)))
			.andExpect(jsonPath("$.page.totalElements").value(4))
			.andExpect(jsonPath("$.summary.warehouse.code").value("MED-01"))
			.andExpect(jsonPath("$.summary.totalProducts").value(4))
			.andExpect(jsonPath("$.summary.totalUnits").value(280))
			.andExpect(jsonPath("$.summary.totalInventoryValue").value(145300000.00));
	}

	@Test
	void inventoryOfUnknownWarehouseIsNotFound() throws Exception {
		mvc.perform(v1(get("/api/products").param("warehouseId", "999")))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(404));
	}

	@Test
	void inventoryWithoutWarehouseIdIsBadRequest() throws Exception {
		mvc.perform(v1(get("/api/products"))).andExpect(status().isBadRequest());
	}

	@Test
	void inventoryWithUnknownSortPropertyIsBadRequest() throws Exception {
		mvc.perform(v1(get("/api/products").param("warehouseId", "1").param("sort", "nope,asc")))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.type", endsWith("invalid-sort")));
	}

	@Test
	void createProductReturnsCreatedWithLocationAndLinks() throws Exception {
		mvc.perform(v1(post("/api/products")).contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT))
			.andExpect(status().isCreated())
			.andExpect(header().string(HttpHeaders.LOCATION, containsString("/api/products/")))
			.andExpect(jsonPath("$.sku").value("TAB-100"))
			.andExpect(jsonPath("$.stockQuantity").value(5))
			.andExpect(jsonPath("$._links.self.href").exists())
			.andExpect(jsonPath("$._links.warehouse.href", endsWith("/api/warehouses/1")))
			.andExpect(jsonPath("$._links.inventory.href", containsString("warehouseId=1")))
			.andExpect(jsonPath("$._links.update-stock.href", endsWith("/stock")));
	}

	@Test
	void createdProductIsVisibleInCachedInventory() throws Exception {
		mvc.perform(v1(get("/api/products").param("warehouseId", "1")))
			.andExpect(jsonPath("$.page.totalElements").value(4));
		mvc.perform(v1(post("/api/products")).contentType(MediaType.APPLICATION_JSON).content(NEW_PRODUCT))
			.andExpect(status().isCreated());
		mvc.perform(v1(get("/api/products").param("warehouseId", "1")))
			.andExpect(jsonPath("$.page.totalElements").value(5));
	}

	@Test
	void createProductWithInvalidBodyReturnsValidationProblem() throws Exception {
		String invalid = """
				{"warehouseId": 1, "sku": "", "name": "X", "category": "C", "unitPrice": -1, "initialStock": -2}
				""";
		mvc.perform(v1(post("/api/products")).contentType(MediaType.APPLICATION_JSON).content(invalid))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.type", endsWith("validation-error")))
			.andExpect(jsonPath("$.errors", hasSize(3)));
	}

	@Test
	void createProductWithDuplicateSkuIsConflict() throws Exception {
		String duplicate = NEW_PRODUCT.replace("TAB-100", "LAP-001");
		mvc.perform(v1(post("/api/products")).contentType(MediaType.APPLICATION_JSON).content(duplicate))
			.andExpect(status().isConflict());
	}

	@Test
	void stockAdjustmentCannotMakeStockNegative() throws Exception {
		// Product 12 (COF-004 in CLO-01) is seeded with stock 0.
		mvc.perform(v1(patch("/api/products/12/stock")).contentType(MediaType.APPLICATION_JSON)
			.content("{\"quantity\": -1}"))
			.andExpect(status().isUnprocessableContent())
			.andExpect(jsonPath("$.type", endsWith("business-rule-violation")));
	}

	@Test
	void stockAdjustmentAppliesDelta() throws Exception {
		mvc.perform(v1(get("/api/products/1"))).andExpect(jsonPath("$.stockQuantity").value(25));
		mvc.perform(v1(patch("/api/products/1/stock")).contentType(MediaType.APPLICATION_JSON)
			.content("{\"quantity\": -5}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.stockQuantity").value(20));
		mvc.perform(v1(get("/api/products/1"))).andExpect(jsonPath("$.stockQuantity").value(20));
	}

	@Test
	void unknownProductIsNotFound() throws Exception {
		mvc.perform(v2(get("/api/products/9999"))).andExpect(status().isNotFound());
	}

	@Test
	void deletingWarehouseWithProductsIsConflict() throws Exception {
		mvc.perform(v1(delete("/api/warehouses/1"))).andExpect(status().isConflict());
	}

	@Test
	void warehouseLifecycle() throws Exception {
		String body = """
				{"code": "BAQ-01", "name": "Barranquilla Port", "city": "Barranquilla", "address": "Via 40 # 73-290"}
				""";
		String location = mvc
			.perform(v1(post("/api/warehouses")).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$._links.inventory.href").exists())
			.andReturn()
			.getResponse()
			.getHeader(HttpHeaders.LOCATION);

		mvc.perform(v1(post("/api/warehouses")).contentType(MediaType.APPLICATION_JSON).content(body))
			.andExpect(status().isConflict());
		mvc.perform(v1(delete(location))).andExpect(status().isNoContent());
		mvc.perform(v1(get(location))).andExpect(status().isNotFound());
	}

	@Test
	void warehousesArePaged() throws Exception {
		mvc.perform(v2(get("/api/warehouses").param("size", "2")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$._embedded.warehouses", hasSize(2)))
			.andExpect(jsonPath("$._embedded.warehouses[0]._links.inventory.href").exists())
			.andExpect(jsonPath("$._links.first.href").exists())
			.andExpect(jsonPath("$.page.totalElements").value(3));
	}

	@Test
	void rootExposesLinksToMainCollections() throws Exception {
		mvc.perform(v1(get("/api")))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$._links.self.href").exists())
			.andExpect(jsonPath("$._links.warehouses.href").exists())
			.andExpect(jsonPath("$._links.inventory.href").exists());
	}

	@Test
	void infrastructureEndpointsDoNotRequireVersion() throws Exception {
		mvc.perform(get("/actuator/health")).andExpect(status().isOk());
		mvc.perform(get("/actuator/prometheus")).andExpect(status().isOk());
		mvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.info.title").value("Warehouse Inventory API"))
			.andExpect(jsonPath("$.paths['/api/products'].get.parameters[?(@.name == '%s')].required", ApiVersions.HEADER)
				.value(true));
	}

	@Test
	void corsPreflightIsAllowed() throws Exception {
		mvc.perform(options("/api/products").header(HttpHeaders.ORIGIN, "http://localhost:5173")
			.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
			.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, ApiVersions.HEADER))
			.andExpect(status().isOk())
			.andExpect(header().exists(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
	}

	private static MockHttpServletRequestBuilder v1(MockHttpServletRequestBuilder request) {
		return request.header(ApiVersions.HEADER, "1");
	}

	private static MockHttpServletRequestBuilder v2(MockHttpServletRequestBuilder request) {
		return request.header(ApiVersions.HEADER, "2");
	}

}

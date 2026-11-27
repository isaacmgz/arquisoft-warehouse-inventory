package co.edu.udea.arquisoft.inventory.product.domain;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import co.edu.udea.arquisoft.inventory.warehouse.domain.Warehouse;

/**
 * A product stocked in exactly one warehouse. The SKU is unique per warehouse.
 */
@Entity
@Table(name = "product",
		uniqueConstraints = @UniqueConstraint(name = "uk_product_warehouse_sku", columnNames = { "warehouse_id", "sku" }))
public class Product {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 40)
	private String sku;

	@Column(nullable = false, length = 120)
	private String name;

	@Column(length = 500)
	private String description;

	@Column(nullable = false, length = 60)
	private String category;

	@Column(name = "unit_price", nullable = false, precision = 12, scale = 2)
	private BigDecimal unitPrice;

	@Column(name = "stock_quantity", nullable = false)
	private int stockQuantity;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "warehouse_id", nullable = false)
	private Warehouse warehouse;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

	@Column(name = "updated_at", nullable = false)
	private Instant updatedAt;

	protected Product() {
		// required by JPA
	}

	public Product(Warehouse warehouse, String sku, String name, String description, String category,
			BigDecimal unitPrice, int initialStock) {
		if (initialStock < 0) {
			throw new IllegalArgumentException("initialStock must not be negative");
		}
		this.warehouse = warehouse;
		this.sku = sku;
		this.name = name;
		this.description = description;
		this.category = category;
		this.unitPrice = unitPrice;
		this.stockQuantity = initialStock;
	}

	public void updateDetails(String sku, String name, String description, String category, BigDecimal unitPrice) {
		this.sku = sku;
		this.name = name;
		this.description = description;
		this.category = category;
		this.unitPrice = unitPrice;
	}

	/**
	 * Whether applying the given delta keeps the stock non-negative.
	 */
	public boolean canAdjustStock(int delta) {
		return (long) stockQuantity + delta >= 0;
	}

	@PrePersist
	void onCreate() {
		Instant now = Instant.now();
		this.createdAt = now;
		this.updatedAt = now;
	}

	@PreUpdate
	void onUpdate() {
		this.updatedAt = Instant.now();
	}

	public Long getId() {
		return id;
	}

	public String getSku() {
		return sku;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public String getCategory() {
		return category;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public int getStockQuantity() {
		return stockQuantity;
	}

	public Warehouse getWarehouse() {
		return warehouse;
	}

	public Instant getCreatedAt() {
		return createdAt;
	}

	public Instant getUpdatedAt() {
		return updatedAt;
	}

}

package co.edu.udea.arquisoft.inventory.warehouse.application;

/**
 * Input data needed to create or replace a warehouse.
 */
public record WarehouseCommand(String code, String name, String city, String address) {
}

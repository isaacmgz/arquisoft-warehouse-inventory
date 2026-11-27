-- Demo seed data: three warehouses in Colombian cities and products spread across them.

INSERT INTO warehouse (code, name, city, address) VALUES
    ('MED-01', 'Medellin Central Warehouse', 'Medellin', 'Calle 30 # 65-120, Guayabal'),
    ('BOG-01', 'Bogota North Warehouse', 'Bogota', 'Autopista Norte # 170-45'),
    ('CLO-01', 'Cali South Warehouse', 'Cali', 'Carrera 100 # 16-20, Valle del Lili');

INSERT INTO product (warehouse_id, sku, name, description, category, unit_price, stock_quantity) VALUES
    ((SELECT id FROM warehouse WHERE code = 'MED-01'), 'LAP-001', 'Laptop 14"', 'Business laptop, 16 GB RAM, 512 GB SSD', 'Electronics', 3200000.00, 25),
    ((SELECT id FROM warehouse WHERE code = 'MED-01'), 'MON-002', 'Monitor 27"', 'QHD IPS monitor', 'Electronics', 1150000.00, 40),
    ((SELECT id FROM warehouse WHERE code = 'MED-01'), 'CHR-003', 'Ergonomic Chair', 'Mesh office chair with lumbar support', 'Furniture', 780000.00, 15),
    ((SELECT id FROM warehouse WHERE code = 'MED-01'), 'COF-004', 'Coffee Beans 500 g', 'Colombian specialty coffee, medium roast', 'Groceries', 38000.00, 200),
    ((SELECT id FROM warehouse WHERE code = 'BOG-01'), 'LAP-001', 'Laptop 14"', 'Business laptop, 16 GB RAM, 512 GB SSD', 'Electronics', 3250000.00, 18),
    ((SELECT id FROM warehouse WHERE code = 'BOG-01'), 'KEY-005', 'Mechanical Keyboard', 'Spanish layout, brown switches', 'Electronics', 320000.00, 60),
    ((SELECT id FROM warehouse WHERE code = 'BOG-01'), 'DSK-006', 'Standing Desk', 'Electric height-adjustable desk', 'Furniture', 1450000.00, 8),
    ((SELECT id FROM warehouse WHERE code = 'BOG-01'), 'PAP-007', 'Printer Paper A4', 'Box of 10 reams, 75 g', 'Office Supplies', 165000.00, 120),
    ((SELECT id FROM warehouse WHERE code = 'CLO-01'), 'MOU-008', 'Wireless Mouse', 'Rechargeable ergonomic mouse', 'Electronics', 95000.00, 150),
    ((SELECT id FROM warehouse WHERE code = 'CLO-01'), 'HDP-009', 'Headphones', 'Noise-cancelling over-ear headphones', 'Electronics', 690000.00, 35),
    ((SELECT id FROM warehouse WHERE code = 'CLO-01'), 'SHF-010', 'Storage Shelf', 'Five-level steel shelf', 'Furniture', 420000.00, 22),
    ((SELECT id FROM warehouse WHERE code = 'CLO-01'), 'COF-004', 'Coffee Beans 500 g', 'Colombian specialty coffee, medium roast', 'Groceries', 36500.00, 0);

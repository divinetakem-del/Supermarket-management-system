-- =====================================================================
-- SuperGest - fictitious sample data. Run after 01_schema.sql.
-- Dates are relative to today, so the demonstration always looks recent.
--
-- Demo accounts (username / password):
--   admin   / Admin@2026      Administrator
--   manager / Manager@2026    Manager
--   officer / Officer@2026    Purchasing officer
--   store   / Store@2026      Storekeeper
--   cashier / Cashier@2026    Cashier
-- Only the BCrypt hash of each password is stored.
-- =====================================================================

INSERT INTO app_user (id, username, password_hash, full_name, role) VALUES
(1, 'admin',   '$2a$12$iuQvexftUFszfB.AMLq27eh9.S5tFI8h5K34TzDtPe5j.gzBAJfv.', 'Demo Administrator', 'ADMINISTRATOR'),
(2, 'manager', '$2a$12$RiHMNWfXoqQRAtOg2w.F4.JGNjMQv08xMHMVeMc1Qh5w/a1vBXfru', 'Demo Manager', 'MANAGER'),
(3, 'officer', '$2a$12$m0aWZDoXj79CdLHsU.o6N.9YhEb5EKINn1sy5C7RDadN6hP5jWoVO', 'Demo Purchasing Officer', 'PURCHASING_OFFICER'),
(4, 'store',   '$2a$12$5QYh/rM8zLFombsxliZBLOo0evqVxR76PeFFfrOzmiCcJJX7Q6sXa', 'Demo Storekeeper', 'STOREKEEPER'),
(5, 'cashier', '$2a$12$XpXmHF8g4TXZphC7ecXg6uLJaWc6E7HqxwWZ3.tKn/FkKX5F/vrj.', 'Demo Cashier', 'CASHIER');

INSERT INTO location (id, name, type) VALUES
(1, 'Central warehouse', 'WAREHOUSE'),
(2, 'Storeroom', 'STOREROOM'),
(3, 'Shop floor', 'SHELF');

INSERT INTO category (id, name, parent_id) VALUES
(1, 'Food', NULL),
(2, 'Drinks', NULL),
(3, 'Household', NULL),
(4, 'Personal care', NULL),
(5, 'Rice and cereals', 1),
(6, 'Oils and sauces', 1),
(7, 'Dairy products', 1),
(8, 'Water', 2),
(9, 'Juices and sodas', 2),
(10, 'Cleaning products', 3),
(11, 'Soaps and shampoos', 4);

INSERT INTO product (id, code, barcode, name, category_id, unit, purchase_price, selling_price,
                     vat_rate, reorder_level, expiry_tracked) VALUES
(1,  'RIC-001', '6170000000011', 'Long grain rice 5 kg',       5, 'PACK',     2600, 3200, 19.25, 40, FALSE),
(2,  'RIC-002', '6170000000028', 'Perfumed rice 25 kg',        5, 'PACK',    12500, 14800, 19.25, 15, FALSE),
(3,  'CER-001', '6170000000035', 'Corn flour 1 kg',            5, 'PACK',      450, 600, 19.25, 50, TRUE),
(4,  'CER-002', '6170000000042', 'Spaghetti 500 g',            5, 'PACK',      320, 450, 19.25, 80, TRUE),
(5,  'OIL-001', '6170000000059', 'Refined palm oil 1 L',       6, 'PIECE',    1050, 1300, 19.25, 60, TRUE),
(6,  'OIL-002', '6170000000066', 'Soybean oil 5 L',            6, 'PIECE',    5600, 6700, 19.25, 20, TRUE),
(7,  'SAU-001', '6170000000073', 'Tomato paste 400 g',         6, 'PIECE',     480, 650, 19.25, 70, TRUE),
(8,  'DAI-001', '6170000000080', 'Powdered milk 400 g',        7, 'PIECE',    1900, 2400, 19.25, 40, TRUE),
(9,  'DAI-002', '6170000000097', 'Plain yoghurt 125 g',        7, 'PIECE',     180, 250, 19.25, 100, TRUE),
(10, 'WAT-001', '6170000000103', 'Mineral water 1.5 L',        8, 'PIECE',     260, 350, 19.25, 120, TRUE),
(11, 'WAT-002', '6170000000110', 'Mineral water 10 L',         8, 'PIECE',     950, 1250, 19.25, 30, TRUE),
(12, 'JUI-001', '6170000000127', 'Pineapple juice 1 L',        9, 'PIECE',     700, 950, 19.25, 50, TRUE),
(13, 'JUI-002', '6170000000134', 'Orange soda 33 cl',          9, 'PIECE',     280, 400, 19.25, 100, TRUE),
(14, 'JUI-003', '6170000000141', 'Ginger drink 50 cl',         9, 'PIECE',     350, 500, 19.25, 60, TRUE),
(15, 'CLE-001', '6170000000158', 'Bleach 1 L',                10, 'PIECE',     420, 600, 19.25, 40, FALSE),
(16, 'CLE-002', '6170000000165', 'Washing powder 1 kg',       10, 'PACK',     1150, 1500, 19.25, 40, FALSE),
(17, 'CLE-003', '6170000000172', 'Dish washing liquid 750 ml',10, 'PIECE',     780, 1050, 19.25, 35, FALSE),
(18, 'SOA-001', '6170000000189', 'Household soap 400 g',      11, 'PIECE',     380, 500, 19.25, 90, FALSE),
(19, 'SOA-002', '6170000000196', 'Family shampoo 500 ml',     11, 'PIECE',    1450, 1950, 19.25, 25, FALSE),
(20, 'SOA-003', '6170000000202', 'Toothpaste 100 ml',         11, 'PIECE',     620, 850, 19.25, 50, TRUE);

INSERT INTO supplier (id, name, contact_person, phone, email, address, payment_terms_days) VALUES
(1, 'Wouri Food Distribution', 'Alice Sample', '+237 600 00 00 01', 'orders@wourifood.example', 'Bonaberi, Douala', 30),
(2, 'Mfoundi Beverages', 'Boris Sample', '+237 600 00 00 02', 'sales@mfoundibev.example', 'Mvan, Yaounde', 15),
(3, 'Littoral Clean Supplies', 'Carine Sample', '+237 600 00 00 03', 'contact@littoralclean.example', 'Akwa, Douala', 45),
(4, 'Noun Dairy Cooperative', 'Daniel Sample', '+237 600 00 00 04', NULL, 'Foumbot', 7);

INSERT INTO supplier_product (supplier_id, product_id, supply_price) VALUES
(1, 1, 2600), (1, 2, 12500), (1, 3, 450), (1, 4, 320), (1, 5, 1050), (1, 6, 5600), (1, 7, 480), (1, 8, 1950),
(2, 10, 260), (2, 11, 950), (2, 12, 700), (2, 13, 280), (2, 14, 350),
(3, 15, 420), (3, 16, 1150), (3, 17, 780), (3, 18, 380), (3, 19, 1450), (3, 20, 620),
(4, 8, 1900), (4, 9, 180);

-- Five orders, one per status -----------------------------------------
INSERT INTO purchase_order (id, order_number, supplier_id, status, order_date, expected_date, notes,
                            created_by, approved_by, sent_at) VALUES
(1, CONCAT('PO-', YEAR(CURDATE()), '-0001'), 1, 'RECEIVED',           CURDATE() - INTERVAL 40 DAY, CURDATE() - INTERVAL 35 DAY, NULL, 3, 2, NOW() - INTERVAL 40 DAY),
(2, CONCAT('PO-', YEAR(CURDATE()), '-0002'), 2, 'PARTIALLY_RECEIVED', CURDATE() - INTERVAL 12 DAY, CURDATE() - INTERVAL 8 DAY,  'Deliver in the morning', 3, 2, NOW() - INTERVAL 12 DAY),
(3, CONCAT('PO-', YEAR(CURDATE()), '-0003'), 3, 'SENT',               CURDATE() - INTERVAL 3 DAY,  CURDATE() + INTERVAL 4 DAY,  NULL, 3, 2, NOW() - INTERVAL 3 DAY),
(4, CONCAT('PO-', YEAR(CURDATE()), '-0004'), 4, 'DRAFT',              CURDATE(),                   CURDATE() + INTERVAL 5 DAY,  'Refrigerated transport', 3, NULL, NULL),
(5, CONCAT('PO-', YEAR(CURDATE()), '-0005'), 3, 'CANCELLED',          CURDATE() - INTERVAL 20 DAY, NULL, 'Ordered twice by mistake', 3, NULL, NULL);

INSERT INTO purchase_order_line (id, purchase_order_id, product_id, quantity_ordered, unit_cost, vat_rate) VALUES
(1, 1, 1, 100, 2600, 19.25),
(2, 1, 5, 120, 1050, 19.25),
(3, 1, 7, 150, 480, 19.25),
(4, 2, 10, 300, 260, 19.25),
(5, 2, 13, 240, 280, 19.25),
(6, 3, 15, 80, 420, 19.25),
(7, 3, 16, 60, 1150, 19.25),
(8, 3, 18, 200, 380, 19.25),
(9, 4, 9, 200, 180, 19.25),
(10, 4, 8, 50, 1900, 19.25),
(11, 5, 17, 40, 780, 19.25);

INSERT INTO goods_receipt (id, receipt_number, purchase_order_id, location_id, received_by, received_at) VALUES
(1, CONCAT('GR-', YEAR(CURDATE()), '-0001'), 1, 1, 4, NOW() - INTERVAL 35 DAY),
(2, CONCAT('GR-', YEAR(CURDATE()), '-0002'), 2, 2, 4, NOW() - INTERVAL 8 DAY);

INSERT INTO goods_receipt_line (goods_receipt_id, purchase_order_line_id, quantity, expiry_date) VALUES
(1, 1, 100, NULL),
(1, 2, 120, CURDATE() + INTERVAL 300 DAY),
(1, 3, 150, CURDATE() + INTERVAL 400 DAY),
(2, 4, 200, CURDATE() + INTERVAL 250 DAY),
(2, 5, 240, CURDATE() + INTERVAL 180 DAY);

INSERT INTO document_sequence (prefix, year, last_number) VALUES
('PO', YEAR(CURDATE()), 5),
('GR', YEAR(CURDATE()), 2);

-- Stock and its movements correspond exactly to the two deliveries above.
INSERT INTO stock (product_id, location_id, quantity) VALUES
(1, 1, 100), (5, 1, 120), (7, 1, 150), (10, 2, 200), (13, 2, 240);

INSERT INTO stock_movement (product_id, location_id, type, quantity, reason, user_id, created_at) VALUES
(1, 1, 'PURCHASE', 100, 'Delivery of order 1', 4, NOW() - INTERVAL 35 DAY),
(5, 1, 'PURCHASE', 120, 'Delivery of order 1', 4, NOW() - INTERVAL 35 DAY),
(7, 1, 'PURCHASE', 150, 'Delivery of order 1', 4, NOW() - INTERVAL 35 DAY),
(10, 2, 'PURCHASE', 200, 'Delivery of order 2', 4, NOW() - INTERVAL 8 DAY),
(13, 2, 'PURCHASE', 240, 'Delivery of order 2', 4, NOW() - INTERVAL 8 DAY);

-- Order 1 is worth 458 000 FCFA + 88 165 VAT = 546 165 FCFA, fully invoiced and partly paid.
INSERT INTO supplier_invoice (id, supplier_id, invoice_number, purchase_order_id, invoice_date, due_date,
                              amount, created_by) VALUES
(1, 1, 'WFD-1042', 1, CURDATE() - INTERVAL 34 DAY, CURDATE() - INTERVAL 4 DAY, 546165, 3);

INSERT INTO supplier_payment (invoice_id, method, amount, reference, payment_date, recorded_by) VALUES
(1, 'BANK_TRANSFER', 300000, 'TRF-DEMO-0001', CURDATE() - INTERVAL 20 DAY, 3);

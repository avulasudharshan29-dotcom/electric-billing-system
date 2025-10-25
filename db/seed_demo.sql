-- Voltoria - Demo Seed Data
-- Run: mysql -u voltorio_user -p voltorio < db/seed_demo.sql
USE voltorio;

-- Basic settings
INSERT INTO settings (name, value, description)
VALUES
  ('co2_factor', '0.82', 'kg CO2 per kWh'),
  ('currency', 'USD', 'Default currency')
ON DUPLICATE KEY UPDATE value = VALUES(value), description = VALUES(description);

-- Customers
INSERT INTO customers (account_number, name, email, phone, address, active)
VALUES
  ('ACC1001', 'Alice Johnson', 'alice@example.com', '+1-555-0101', '101 Main St, Springfield', 1),
  ('ACC1002', 'Bob Smith', 'bob@example.com', '+1-555-0102', '202 Market Ave, Shelbyville', 1)
ON DUPLICATE KEY UPDATE name = VALUES(name), email = VALUES(email), phone = VALUES(phone), address = VALUES(address), active = VALUES(active);

-- Users (bcrypt hashes precomputed for password 'password')
-- You may replace these with your own hashes.
-- Example jBCrypt hash for 'password': $2a$10$7EqJtq98hPqEX7fNZaFWoOhi5IVx1sxi4iFf9Pp3WQ8b7a7F8B/9.
INSERT INTO users (username, password_hash, role, customer_id)
SELECT 'admin', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5IVx1sxi4iFf9Pp3WQ8b7a7F8B/9.', 'ADMIN', NULL
WHERE NOT EXISTS (SELECT 1 FROM users WHERE username = 'admin');

INSERT INTO users (username, password_hash, role, customer_id)
SELECT 'alice', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5IVx1sxi4iFf9Pp3WQ8b7a7F8B/9.', 'CONSUMER', c.id
FROM customers c WHERE c.account_number = 'ACC1001'
AND NOT EXISTS (SELECT 1 FROM users WHERE username = 'alice');

INSERT INTO users (username, password_hash, role, customer_id)
SELECT 'bob', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5IVx1sxi4iFf9Pp3WQ8b7a7F8B/9.', 'CONSUMER', c.id
FROM customers c WHERE c.account_number = 'ACC1002'
AND NOT EXISTS (SELECT 1 FROM users WHERE username = 'karthikeya');

-- Tariff plan (one simple slabbed plan with optional TOU)
INSERT INTO tariff_plans (name, description, currency, fixed_charge, effective_from, is_tou)
VALUES ('Residential-Std', 'Residential standard plan with 3 slabs and TOU', 'USD', 5.00, DATE_SUB(CURDATE(), INTERVAL 1 YEAR), 1)
ON DUPLICATE KEY UPDATE description = VALUES(description), fixed_charge = VALUES(fixed_charge), is_tou = VALUES(is_tou);

-- Retrieve plan id
SET @plan_id = (SELECT id FROM tariff_plans WHERE name = 'Residential-Std');

-- Tariff slabs (kWh ranges and rates)
INSERT INTO tariff_slabs (tariff_plan_id, min_kwh, max_kwh, rate_per_kwh, sort_order) VALUES
  (@plan_id, 0.000,   100.000, 0.10, 1),
  (@plan_id, 100.000, 300.000, 0.15, 2),
  (@plan_id, 300.000, NULL,    0.20, 3);

-- TOU windows (simple 2-window model)
INSERT INTO tou_windows (tariff_plan_id, name, start_time, end_time, rate_multiplier) VALUES
  (@plan_id, 'OFF-PEAK', '22:00:00', '06:00:00', 0.900), -- crosses midnight
  (@plan_id, 'PEAK',     '06:00:00', '22:00:00', 1.100);

-- Six months of monthly consumption for both customers (simple realistic variance)
-- Use first day-of-month convention
SET @start_month = DATE_FORMAT(DATE_SUB(CURDATE(), INTERVAL 6 MONTH), '%Y-%m-01');

-- Helper: insert readings for a customer with slight randomness around base usage
-- Note: Using deterministic pattern without RAND() for idempotency on re-run.

-- Alice: generally 220-280 kWh/month
SET @cust_alice = (SELECT id FROM customers WHERE account_number = 'ACC1001');
SET @m0 = DATE(@start_month);
INSERT INTO consumption_readings (customer_id, reading_month, kwh) VALUES
  (@cust_alice, @m0,                 240.000),
  (@cust_alice, DATE_ADD(@m0, INTERVAL 1 MONTH), 260.000),
  (@cust_alice, DATE_ADD(@m0, INTERVAL 2 MONTH), 230.000),
  (@cust_alice, DATE_ADD(@m0, INTERVAL 3 MONTH), 275.000),
  (@cust_alice, DATE_ADD(@m0, INTERVAL 4 MONTH), 255.000),
  (@cust_alice, DATE_ADD(@m0, INTERVAL 5 MONTH), 268.000)
ON DUPLICATE KEY UPDATE kwh = VALUES(kwh);

-- Bob: generally 350-460 kWh/month
SET @cust_bob = (SELECT id FROM customers WHERE account_number = 'ACC1002');
INSERT INTO consumption_readings (customer_id, reading_month, kwh) VALUES
  (@cust_bob, @m0,                 360.000),
  (@cust_bob, DATE_ADD(@m0, INTERVAL 1 MONTH), 380.000),
  (@cust_bob, DATE_ADD(@m0, INTERVAL 2 MONTH), 420.000),
  (@cust_bob, DATE_ADD(@m0, INTERVAL 3 MONTH), 390.000),
  (@cust_bob, DATE_ADD(@m0, INTERVAL 4 MONTH), 410.000),
  (@cust_bob, DATE_ADD(@m0, INTERVAL 5 MONTH), 445.000)
ON DUPLICATE KEY UPDATE kwh = VALUES(kwh);



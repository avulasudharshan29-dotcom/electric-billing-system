-- Voltoria - Database Schema (MySQL)
-- Run: mysql -u root -p voltorio < db/schema.sql

-- Create database (optional if already created externally)
CREATE DATABASE IF NOT EXISTS voltorio CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE voltorio;

-- Drop existing tables in FK-safe order for idempotent re-runs (DEV ONLY)
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS payments;
DROP TABLE IF EXISTS bills;
DROP TABLE IF EXISTS consumption_readings;
DROP TABLE IF EXISTS tou_windows;
DROP TABLE IF EXISTS tariff_slabs;
DROP TABLE IF EXISTS tariff_plans;
DROP TABLE IF EXISTS users;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS settings;
SET FOREIGN_KEY_CHECKS = 1;

-- settings: generic key-value configuration holder
CREATE TABLE settings (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(128) NOT NULL UNIQUE,
  value VARCHAR(2048) NULL,
  description VARCHAR(512) NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id)
) ENGINE=InnoDB;

-- customers: consumers who receive electric bills
CREATE TABLE customers (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  account_number VARCHAR(64) NOT NULL,
  name VARCHAR(200) NOT NULL,
  email VARCHAR(200) NULL,
  phone VARCHAR(40) NULL,
  address VARCHAR(500) NULL,
  active TINYINT(1) NOT NULL DEFAULT 1,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_customers_account (account_number)
) ENGINE=InnoDB;

-- users: application users (admin and consumer). Consumers may link to a customer.
CREATE TABLE users (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  username VARCHAR(100) NOT NULL,
  password_hash VARCHAR(100) NOT NULL, -- BCrypt hash
  role ENUM('ADMIN','CONSUMER') NOT NULL,
  customer_id BIGINT UNSIGNED NULL, -- link for consumer accounts
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_users_username (username),
  KEY idx_users_customer (customer_id),
  CONSTRAINT fk_users_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- tariff_plans: pricing plans (can be slab-based, with optional TOU multiplier)
CREATE TABLE tariff_plans (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  name VARCHAR(150) NOT NULL,
  description VARCHAR(500) NULL,
  currency CHAR(3) NOT NULL DEFAULT 'USD',
  fixed_charge DECIMAL(10,2) NOT NULL DEFAULT 0.00, -- monthly fixed fee
  effective_from DATE NOT NULL,
  effective_to DATE NULL,
  is_tou TINYINT(1) NOT NULL DEFAULT 0, -- if true, TOU windows are considered
  PRIMARY KEY (id),
  UNIQUE KEY uk_tariff_name (name)
) ENGINE=InnoDB;

-- tariff_slabs: tiered energy rates within a plan
CREATE TABLE tariff_slabs (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  tariff_plan_id BIGINT UNSIGNED NOT NULL,
  min_kwh DECIMAL(10,3) NOT NULL DEFAULT 0.000, -- inclusive lower bound
  max_kwh DECIMAL(10,3) NULL, -- exclusive upper bound; NULL = open-ended
  rate_per_kwh DECIMAL(10,4) NOT NULL, -- base rate applied per kWh
  sort_order INT NOT NULL DEFAULT 0,
  PRIMARY KEY (id),
  KEY idx_slabs_plan (tariff_plan_id),
  CONSTRAINT fk_slabs_plan FOREIGN KEY (tariff_plan_id) REFERENCES tariff_plans(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- tou_windows: time-of-use windows for a plan (optional multipliers)
CREATE TABLE tou_windows (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  tariff_plan_id BIGINT UNSIGNED NOT NULL,
  name VARCHAR(100) NOT NULL, -- e.g., PEAK, OFF-PEAK
  start_time TIME NOT NULL,
  end_time TIME NOT NULL, -- if end < start, interpret as crossing midnight
  rate_multiplier DECIMAL(6,3) NOT NULL DEFAULT 1.000, -- multiplier to base rates
  PRIMARY KEY (id),
  KEY idx_tou_plan (tariff_plan_id),
  CONSTRAINT fk_tou_plan FOREIGN KEY (tariff_plan_id) REFERENCES tariff_plans(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- consumption_readings: aggregated monthly kWh per customer (optionally per TOU window)
CREATE TABLE consumption_readings (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_id BIGINT UNSIGNED NOT NULL,
  reading_month DATE NOT NULL, -- first day of month representing the period
  kwh DECIMAL(10,3) NOT NULL, -- total energy consumed in the month
  tou_window_id BIGINT UNSIGNED NULL, -- optional split by TOU bucket
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_reading_unique (customer_id, reading_month, tou_window_id),
  KEY idx_readings_customer_month (customer_id, reading_month),
  CONSTRAINT fk_readings_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_readings_tou FOREIGN KEY (tou_window_id) REFERENCES tou_windows(id)
    ON DELETE SET NULL ON UPDATE CASCADE
) ENGINE=InnoDB;

-- bills: computed monthly bills
CREATE TABLE bills (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  customer_id BIGINT UNSIGNED NOT NULL,
  billing_month DATE NOT NULL, -- same convention as readings
  issue_date DATE NOT NULL,
  due_date DATE NOT NULL,
  tariff_plan_id BIGINT UNSIGNED NOT NULL,
  total_kwh DECIMAL(10,3) NOT NULL,
  amount_due DECIMAL(12,2) NOT NULL,
  co2_kg DECIMAL(12,3) NULL, -- derived using settings.co2_factor
  status ENUM('DRAFT','ISSUED','PAID','OVERDUE') NOT NULL DEFAULT 'DRAFT',
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_bill_customer_month (customer_id, billing_month),
  KEY idx_bills_customer (customer_id),
  CONSTRAINT fk_bills_customer FOREIGN KEY (customer_id) REFERENCES customers(id)
    ON DELETE CASCADE ON UPDATE CASCADE,
  CONSTRAINT fk_bills_plan FOREIGN KEY (tariff_plan_id) REFERENCES tariff_plans(id)
    ON DELETE RESTRICT ON UPDATE CASCADE
) ENGINE=InnoDB;

-- payments: records of bill payments
CREATE TABLE payments (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  bill_id BIGINT UNSIGNED NOT NULL,
  payment_date DATETIME NOT NULL,
  amount DECIMAL(12,2) NOT NULL,
  method VARCHAR(50) NOT NULL, -- e.g., CASH, CARD, UPI
  txn_ref VARCHAR(128) NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uk_payments_txn_ref (txn_ref),
  KEY idx_payments_bill (bill_id),
  CONSTRAINT fk_payments_bill FOREIGN KEY (bill_id) REFERENCES bills(id)
    ON DELETE CASCADE ON UPDATE CASCADE
) ENGINE=InnoDB;

-- voltage_readings: smart meter voltage monitoring data
CREATE TABLE voltage_readings (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  meter_id VARCHAR(50) NOT NULL,
  house_name VARCHAR(200) NOT NULL,
  voltage_value DECIMAL(6,2) NOT NULL,
  status ENUM('NORMAL','HIGH','LOW') NOT NULL,
  reading_timestamp TIMESTAMP NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_voltage_meter (meter_id),
  KEY idx_voltage_timestamp (reading_timestamp),
  KEY idx_voltage_status (status),
  KEY idx_voltage_meter_time (meter_id, reading_timestamp)
) ENGINE=InnoDB;

-- voltage_alerts: log of voltage alert events
CREATE TABLE voltage_alerts (
  id BIGINT UNSIGNED NOT NULL AUTO_INCREMENT,
  meter_id VARCHAR(50) NOT NULL,
  house_name VARCHAR(200) NOT NULL,
  voltage_value DECIMAL(6,2) NOT NULL,
  status ENUM('NORMAL','HIGH','LOW') NOT NULL,
  alert_type ENUM('HIGH_VOLTAGE','LOW_VOLTAGE','VOLTAGE_RESTORED') NOT NULL,
  alert_message TEXT NOT NULL,
  is_acknowledged TINYINT(1) NOT NULL DEFAULT 0,
  acknowledged_by VARCHAR(100) NULL,
  acknowledged_at TIMESTAMP NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  KEY idx_alert_meter (meter_id),
  KEY idx_alert_timestamp (created_at),
  KEY idx_alert_type (alert_type),
  KEY idx_alert_acknowledged (is_acknowledged)
) ENGINE=InnoDB;



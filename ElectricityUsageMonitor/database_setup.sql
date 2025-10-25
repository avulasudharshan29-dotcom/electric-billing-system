-- Smart Electricity Usage Monitor - Database Setup
-- Run this script in MySQL to create the database and table

CREATE DATABASE electricity_db;
USE electricity_db;

CREATE TABLE usage_data (
    id INT AUTO_INCREMENT PRIMARY KEY,
    timestamp DATETIME,
    usage DOUBLE
);

-- Insert sample data with a spike for testing
INSERT INTO usage_data (timestamp, usage) VALUES
('2025-10-10 10:00:00', 4.2),
('2025-10-11 10:00:00', 4.5),
('2025-10-12 10:00:00', 5.0),
('2025-10-13 10:00:00', 9.8),  -- spike
('2025-10-14 10:00:00', 4.8),
('2025-10-15 10:00:00', 5.2);

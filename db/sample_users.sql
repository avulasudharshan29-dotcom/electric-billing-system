-- Sample user creation (if not using seed_demo.sql)
-- Password for both is 'password' (jBCrypt hash shown below)
USE voltorio;

INSERT INTO users (username, password_hash, role, customer_id)
VALUES ('admin2', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5IVx1sxi4iFf9Pp3WQ8b7a7F8B/9.', 'ADMIN', NULL)
ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash);

INSERT INTO users (username, password_hash, role, customer_id)
SELECT 'consumer2', '$2a$10$7EqJtq98hPqEX7fNZaFWoOhi5IVx1sxi4iFf9Pp3WQ8b7a7F8B/9.', 'CONSUMER', c.id
FROM customers c WHERE c.account_number = 'ACC1001'
ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash);



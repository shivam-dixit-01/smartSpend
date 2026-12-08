-- SmartSpend MySQL 8.x Schema (Part 2)
-- Creates database and tables safely without dropping existing data.

CREATE DATABASE IF NOT EXISTS smartspend
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE smartspend;

-- Users table for authentication (BCrypt hashes only, never plain-text passwords)
CREATE TABLE IF NOT EXISTS users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(150) NOT NULL,
  password_hash VARCHAR(100) NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uq_users_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Transactions table prepared for Part 3 (Income & Expense CRUD)
CREATE TABLE IF NOT EXISTS transactions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  type ENUM('INCOME', 'EXPENSE') NOT NULL,
  amount DECIMAL(12, 2) NOT NULL,
  category VARCHAR(60) NOT NULL,
  description VARCHAR(255) NULL,
  transaction_date DATE NOT NULL,
  created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  INDEX idx_transactions_user_date (user_id, transaction_date),
  CONSTRAINT chk_transactions_amount CHECK (amount > 0),
  CONSTRAINT fk_transactions_user FOREIGN KEY (user_id)
    REFERENCES users(id)
    ON DELETE CASCADE
    ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- Optional: Create a dedicated restricted MySQL user instead of using root in runtime
-- Replace 'your_strong_local_password' before running manually in MySQL:
-- CREATE USER IF NOT EXISTS 'smartspend_app'@'localhost' IDENTIFIED BY 'your_strong_local_password';
-- GRANT SELECT, INSERT, UPDATE, DELETE ON smartspend.* TO 'smartspend_app'@'localhost';
-- FLUSH PRIVILEGES;

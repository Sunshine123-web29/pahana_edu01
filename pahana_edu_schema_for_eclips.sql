-- 0) Create database (adjust name if you like)
CREATE DATABASE IF NOT EXISTS pahana_edu
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_unicode_ci;

USE pahana_edu;

-- 1) Users (only admin for this project)
CREATE TABLE IF NOT EXISTS users (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  username     VARCHAR(100) NOT NULL,
  password_hash VARCHAR(255) NOT NULL,  -- store app-generated hash (e.g., BCrypt)
  role         VARCHAR(50) NOT NULL DEFAULT 'ADMIN',
  is_active    TINYINT(1) NOT NULL DEFAULT 1,
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_users_username (username)
);

-- Optional: seed an admin (replace the hash with your own at runtime)
-- INSERT INTO users (username, password_hash, role) VALUES
-- ('admin', '$2a$10$replace_with_real_bcrypt_hash', 'ADMIN');

-- 2) Customers
CREATE TABLE IF NOT EXISTS customers (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  account_no    VARCHAR(50) NOT NULL,
  name          VARCHAR(150) NOT NULL,
  address       VARCHAR(255),
  phone         VARCHAR(20),
  units_consumed INT DEFAULT 0, -- app updates; no calc in DB
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_customers_account_no (account_no)
);

-- 3) Items (books/stationery/etc.)
CREATE TABLE IF NOT EXISTS items (
  id           INT AUTO_INCREMENT PRIMARY KEY,
  sku          VARCHAR(50) NOT NULL,
  name         VARCHAR(150) NOT NULL,
  description  VARCHAR(255),
  unit_price   DECIMAL(10,2) NOT NULL DEFAULT 0.00, -- app uses this; no calc in DB
  status       VARCHAR(20) NOT NULL DEFAULT 'ACTIVE', -- e.g., ACTIVE/INACTIVE
  created_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_items_sku (sku)
);

-- 4) Bills (header)
CREATE TABLE IF NOT EXISTS bills (
  id            INT AUTO_INCREMENT PRIMARY KEY,
  bill_no       VARCHAR(50) NOT NULL,
  customer_id   INT NOT NULL,
  bill_date     DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  notes         VARCHAR(255),
  -- store computed numbers from the app; DB does not calculate
  subtotal      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  tax           DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  discount      DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  total         DECIMAL(10,2) NOT NULL DEFAULT 0.00,
  created_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at    TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  UNIQUE KEY uk_bills_bill_no (bill_no),
  KEY idx_bills_customer_id (customer_id),
  CONSTRAINT fk_bills_customer
    FOREIGN KEY (customer_id) REFERENCES customers(id)
    ON UPDATE RESTRICT ON DELETE RESTRICT
);

-- 5) Bill line items (snapshot price & qty at billing time)
CREATE TABLE IF NOT EXISTS bill_items (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  bill_id     INT NOT NULL,
  item_id     INT NOT NULL,
  qty         INT NOT NULL DEFAULT 1,
  unit_price  DECIMAL(10,2) NOT NULL DEFAULT 0.00, -- snapshot from items.unit_price
  line_total  DECIMAL(10,2) NOT NULL DEFAULT 0.00, -- app-calculated; stored only
  KEY idx_bill_items_bill_id (bill_id),
  KEY idx_bill_items_item_id (item_id),
  CONSTRAINT fk_bill_items_bill
    FOREIGN KEY (bill_id) REFERENCES bills(id)
    ON UPDATE RESTRICT ON DELETE CASCADE,
  CONSTRAINT fk_bill_items_item
    FOREIGN KEY (item_id) REFERENCES items(id)
    ON UPDATE RESTRICT ON DELETE RESTRICT
);

-- (Optional) 6) Tariffs table if you also bill by "units consumed"
-- Not used for DB-side calc; app reads from here to compute totals
CREATE TABLE IF NOT EXISTS tariffs (
  id          INT AUTO_INCREMENT PRIMARY KEY,
  name        VARCHAR(100) NOT NULL,
  unit_rate   DECIMAL(10,4) NOT NULL DEFAULT 0.0000,
  is_active   TINYINT(1) NOT NULL DEFAULT 1,
  created_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at  TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- (Optional) Basic indexes to speed up lookups
CREATE INDEX idx_customers_name ON customers(name);
CREATE INDEX idx_items_name ON items(name);
CREATE INDEX idx_bills_bill_date ON bills(bill_date);

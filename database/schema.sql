-- Personal Expense Tracker: optional explicit schema. Hibernate update also creates these tables.
CREATE DATABASE IF NOT EXISTS personal_expense_tracker CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE personal_expense_tracker;
CREATE TABLE IF NOT EXISTS accounts (id BIGINT PRIMARY KEY AUTO_INCREMENT, name VARCHAR(80) NOT NULL, email VARCHAR(160) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, currency VARCHAR(3) NOT NULL, demo BIT NOT NULL);
CREATE TABLE IF NOT EXISTS categories (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, name VARCHAR(60) NOT NULL, UNIQUE KEY uk_category_name(user_id,name), FOREIGN KEY(user_id) REFERENCES accounts(id));
CREATE TABLE IF NOT EXISTS entries (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, category_id BIGINT NOT NULL, amount DECIMAL(15,2) NOT NULL, type VARCHAR(10) NOT NULL, date DATE NOT NULL, payment_method VARCHAR(20) NOT NULL, notes VARCHAR(500), INDEX idx_entry_user_date(user_id,date), FOREIGN KEY(user_id) REFERENCES accounts(id), FOREIGN KEY(category_id) REFERENCES categories(id));
CREATE TABLE IF NOT EXISTS budgets (id BIGINT PRIMARY KEY AUTO_INCREMENT, user_id BIGINT NOT NULL, category_id BIGINT, month VARCHAR(7) NOT NULL, amount DECIMAL(15,2) NOT NULL, INDEX idx_budget_user_month(user_id,month), FOREIGN KEY(user_id) REFERENCES accounts(id), FOREIGN KEY(category_id) REFERENCES categories(id));
-- Demo data is generated transactionally by DemoSeeder using dates relative to first launch.

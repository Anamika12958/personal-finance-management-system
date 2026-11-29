-- ============================================================================
-- Online Personal Finance Management System (MyFinance)
-- Database Schema & Seed Data for MySQL 8.0+
-- ============================================================================

CREATE DATABASE IF NOT EXISTS personal_finance_db
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE personal_finance_db;

-- ----------------------------------------------------------------------------
-- 1. Users Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER',
    phone VARCHAR(20) NULL,
    income DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    INDEX idx_users_role (role),
    INDEX idx_users_email (email)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 2. Expenses Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS expenses (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    amount DECIMAL(12, 2) NOT NULL,
    expense_date DATE NOT NULL,
    description VARCHAR(255) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_expenses_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_expenses_user_date (user_id, expense_date),
    INDEX idx_expenses_category (category)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 3. Budgets Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS budgets (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    category VARCHAR(50) NOT NULL,
    budget_limit DECIMAL(12, 2) NOT NULL,
    month_year VARCHAR(7) NOT NULL COMMENT 'Format: YYYY-MM',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_budgets_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uq_budgets_user_cat_month UNIQUE (user_id, category, month_year),
    INDEX idx_budgets_user_month (user_id, month_year)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 4. Advice Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS advice (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    advisor_id INT NOT NULL,
    title VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_advice_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_advice_advisor FOREIGN KEY (advisor_id)
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_advice_user (user_id),
    INDEX idx_advice_advisor (advisor_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 5. Messages Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    receiver_id INT NOT NULL,
    subject VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_messages_sender FOREIGN KEY (sender_id)
        REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_messages_receiver FOREIGN KEY (receiver_id)
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_messages_receiver (receiver_id, is_read),
    INDEX idx_messages_sender (sender_id)
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 6. Security Settings Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS security_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(255) NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 7. System Settings Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS system_settings (
    id INT AUTO_INCREMENT PRIMARY KEY,
    setting_key VARCHAR(100) NOT NULL UNIQUE,
    setting_value VARCHAR(255) NOT NULL,
    description VARCHAR(255) NULL,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

-- ----------------------------------------------------------------------------
-- 8. Feedback Table
-- ----------------------------------------------------------------------------
CREATE TABLE IF NOT EXISTS feedback (
    id INT AUTO_INCREMENT PRIMARY KEY,
    user_id INT NOT NULL,
    subject VARCHAR(150) NOT NULL,
    content TEXT NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_feedback_user FOREIGN KEY (user_id)
        REFERENCES users(id) ON DELETE CASCADE,
    INDEX idx_feedback_status (status)
) ENGINE=InnoDB;

-- ============================================================================
-- Seed Data
-- ============================================================================

-- Sample Users (ADMIN, ADVISOR, USER)
-- Note: Replace password_hash values with BCrypt hashes generated by PasswordService
INSERT INTO users (id, full_name, email, password_hash, role, phone, income, active) VALUES
(1, 'System Admin', 'admin@myfinance.com', ''$2a$10$ni5guJ.TZkZgyX2YcdE8RuKDivi5fBUOOpUvDMyDv8xo9knnz2dku'', 'ADMIN', '555-0100', 0.00, TRUE),
(2, 'Elena Vance', 'advisor@myfinance.com', ''$2a$10$VF7POlyExDac6EXCHsAsc.BnDNRl/4TqkDoPAkkLGoDPTdOYQwAWC'', 'ADVISOR', '555-0101', 9500.00, TRUE),
(3, 'Alex Rivera', 'user@myfinance.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', '555-0102', 5200.00, TRUE),
(4, 'Priya Nair', 'priya@myfinance.com', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'USER', '555-0103', 6400.00, TRUE)
ON DUPLICATE KEY UPDATE email = VALUES(email);

-- Sample Budgets for Alex Rivera (user_id = 3)
INSERT INTO budgets (user_id, category, budget_limit, month_year) VALUES
(3, 'Housing', 1600.00, '2026-11'),
(3, 'Groceries', 500.00, '2026-11'),
(3, 'Utilities', 220.00, '2026-11'),
(3, 'Transportation', 250.00, '2026-11'),
(3, 'Entertainment', 200.00, '2026-11')
ON DUPLICATE KEY UPDATE budget_limit = VALUES(budget_limit);

-- Sample Expenses for Alex Rivera (user_id = 3) & Priya Nair (user_id = 4)
INSERT INTO expenses (user_id, category, amount, expense_date, description) VALUES
(3, 'Housing', 1550.00, '2026-11-01', 'Monthly apartment rent'),
(3, 'Groceries', 132.45, '2026-11-04', 'Weekly supermarket groceries'),
(3, 'Utilities', 98.60, '2026-11-07', 'Electricity and water bill'),
(3, 'Transportation', 65.00, '2026-11-10', 'Monthly transit pass'),
(3, 'Entertainment', 45.00, '2026-11-15', 'Streaming and cinema'),
(4, 'Groceries', 180.00, '2026-11-05', 'Organic market haul');

-- Sample Financial Advice from Elena Vance (advisor_id = 2)
INSERT INTO advice (user_id, advisor_id, title, content, is_read) VALUES
(3, 2, 'Build a 3-Month Emergency Fund', 'Aim to transfer 15% of your monthly income into a high-yield savings account until you reach 3 months of core living expenses.', FALSE),
(4, 2, 'Optimize Discretionary Spending', 'Your grocery and dining categories are well-managed. Consider allocating surplus cash flow into index funds.', TRUE);

-- Sample Messages between User and Advisor
INSERT INTO messages (sender_id, receiver_id, subject, content, is_read) VALUES
(3, 2, 'Question on Monthly Savings Target', 'Hi Elena, should I prioritize paying off my student loan or building the emergency fund first?', FALSE),
(2, 3, 'Re: Question on Monthly Savings Target', 'Hi Alex, start with a 1-month starter emergency buffer, then split extra savings 50/50 between high-interest debt and your emergency fund.', TRUE);

-- Sample Security Settings
INSERT INTO security_settings (setting_key, setting_value, description) VALUES
('password_min_length', '8', 'Minimum required password length for user accounts'),
('max_login_attempts', '5', 'Maximum failed login attempts before temporary lockout'),
('session_timeout_minutes', '30', 'HTTP session inactivity timeout in minutes'),
('require_strong_password', 'true', 'Require mixed case and numeric characters in passwords')
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);

-- Sample System Settings
INSERT INTO system_settings (setting_key, setting_value, description) VALUES
('app_name', 'MyFinance', 'Display name of the application'),
('default_currency', 'USD', 'Default currency code for budgets and expenses'),
('maintenance_mode', 'false', 'Toggle system-wide maintenance mode'),
('allow_registration', 'true', 'Allow new users to self-register')
ON DUPLICATE KEY UPDATE setting_value = VALUES(setting_value);

-- Sample Feedback
INSERT INTO feedback (user_id, subject, content, status) VALUES
(3, 'Great Budget Tracking', 'The monthly category breakdown makes it much easier to stay within my grocery limit.', 'REVIEWED'),
(4, 'Export Feature Request', 'Would love an option to export monthly expenses as CSV.', 'PENDING');


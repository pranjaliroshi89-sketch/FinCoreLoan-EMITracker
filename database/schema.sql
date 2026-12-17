-- ============================================================
-- LOAN AND EMI TRACKER - MySQL Database Schema & Sample Data
-- Database: loan_emi_tracker
-- ============================================================

CREATE DATABASE IF NOT EXISTS loan_emi_tracker;
USE loan_emi_tracker;

-- 1. Borrowers Table
CREATE TABLE IF NOT EXISTS borrowers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(120) NOT NULL,
    email VARCHAR(150) NOT NULL UNIQUE,
    phone_number VARCHAR(20) NOT NULL,
    address VARCHAR(255) NOT NULL,
    date_of_birth DATE NOT NULL,
    government_id_ref VARCHAR(60),
    registration_date DATE NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_borrower_email (email),
    INDEX idx_borrower_name (full_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 2. Loans Table
CREATE TABLE IF NOT EXISTS loans (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    borrower_id BIGINT NOT NULL,
    loan_type VARCHAR(40) NOT NULL,
    principal_amount DECIMAL(15, 2) NOT NULL,
    annual_interest_rate DECIMAL(6, 2) NOT NULL,
    tenure_months INT NOT NULL,
    loan_start_date DATE NOT NULL,
    monthly_emi_amount DECIMAL(15, 2) NOT NULL,
    total_interest DECIMAL(15, 2) NOT NULL,
    total_repayment_amount DECIMAL(15, 2) NOT NULL,
    outstanding_principal DECIMAL(15, 2) NOT NULL,
    loan_status VARCHAR(30) NOT NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_loans_borrower FOREIGN KEY (borrower_id) REFERENCES borrowers(id) ON DELETE CASCADE,
    INDEX idx_loan_borrower (borrower_id),
    INDEX idx_loan_status (loan_status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- 3. EMI Payments Table
CREATE TABLE IF NOT EXISTS emi_payments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    loan_id BIGINT NOT NULL,
    installment_number INT NOT NULL,
    due_date DATE NOT NULL,
    emi_amount DECIMAL(15, 2) NOT NULL,
    paid_amount DECIMAL(15, 2) NOT NULL DEFAULT 0.00,
    payment_date DATE NULL,
    payment_status VARCHAR(30) NOT NULL,
    transaction_reference VARCHAR(100) NULL,
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_emi_loan FOREIGN KEY (loan_id) REFERENCES loans(id) ON DELETE CASCADE,
    CONSTRAINT uk_loan_installment UNIQUE (loan_id, installment_number),
    INDEX idx_emi_loan (loan_id),
    INDEX idx_emi_status (payment_status),
    INDEX idx_emi_due_date (due_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- Note: Admin user and sample borrowers/loans/EMIs are also automatically
-- seeded on application startup by DataInitializer.java if the database is empty.

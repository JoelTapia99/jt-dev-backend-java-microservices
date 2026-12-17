-- BANKING MICROSERVICES
-- PostgreSQL 17
-- Execute each section against its corresponding database.

-- ==========================================
-- DATABASE: customer_db
-- ==========================================

BEGIN;

CREATE TABLE IF NOT EXISTS persons (
                                       id UUID PRIMARY KEY,
                                       name VARCHAR(150) NOT NULL,
    gender VARCHAR(20) NOT NULL,
    age INTEGER NOT NULL,
    identification VARCHAR(30) NOT NULL,
    address VARCHAR(255) NOT NULL,
    phone VARCHAR(30) NOT NULL,

    CONSTRAINT uk_persons_identification
    UNIQUE (identification),

    CONSTRAINT chk_persons_gender
    CHECK (gender IN ('MALE', 'FEMALE', 'OTHER')),

    CONSTRAINT chk_persons_age
    CHECK (age BETWEEN 0 AND 150)
    );

CREATE TABLE IF NOT EXISTS customers (
                                         id UUID PRIMARY KEY,
                                         customer_id UUID NOT NULL,
                                         password_hash VARCHAR(255) NOT NULL,
    active BOOLEAN NOT NULL,

    CONSTRAINT uk_customers_customer_id
    UNIQUE (customer_id),

    CONSTRAINT fk_customers_person
    FOREIGN KEY (id)
    REFERENCES persons (id)
    );

COMMIT;

-- ==========================================
-- DATABASE: account_db
-- ==========================================

BEGIN;

-- ==========================================
-- CUSTOMER REFERENCES
-- ==========================================

CREATE TABLE IF NOT EXISTS customer_references (
                                                   customer_id UUID PRIMARY KEY,
                                                   name VARCHAR(150) NOT NULL,
    active BOOLEAN NOT NULL
    );

-- ==========================================
-- ACCOUNTS
-- ==========================================

CREATE TABLE IF NOT EXISTS accounts (
                                        id UUID PRIMARY KEY,
                                        customer_id UUID NOT NULL,
                                        account_number VARCHAR(20) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    initial_balance NUMERIC(19, 2) NOT NULL,
    available_balance NUMERIC(19, 2) NOT NULL,
    active BOOLEAN NOT NULL,
    version BIGINT NOT NULL,

    CONSTRAINT uk_accounts_account_number
    UNIQUE (account_number),

    CONSTRAINT chk_accounts_account_number
    CHECK (account_number ~ '^[0-9]{6,20}$'),

    CONSTRAINT chk_accounts_account_type
    CHECK (account_type IN ('SAVINGS', 'CHECKING')),

    CONSTRAINT chk_accounts_initial_balance
    CHECK (initial_balance >= 0),

    CONSTRAINT chk_accounts_available_balance
    CHECK (available_balance >= 0),

    CONSTRAINT chk_accounts_version
    CHECK (version >= 0)
    );

CREATE INDEX IF NOT EXISTS idx_accounts_customer_id
    ON accounts (customer_id);

-- ==========================================
-- TRANSACTIONS
-- ==========================================

CREATE TABLE IF NOT EXISTS transactions (
                                            id UUID PRIMARY KEY,
                                            account_id UUID NOT NULL,
                                            transaction_date TIMESTAMP WITH TIME ZONE NOT NULL,
                                            transaction_type VARCHAR(20) NOT NULL,
    amount NUMERIC(19, 2) NOT NULL,
    balance NUMERIC(19, 2) NOT NULL,
    sequence_number BIGINT NOT NULL,

    CONSTRAINT fk_transactions_account
    FOREIGN KEY (account_id)
    REFERENCES accounts (id),

    CONSTRAINT uk_transactions_account_sequence
    UNIQUE (account_id, sequence_number),

    CONSTRAINT chk_transactions_type
    CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL')),

    CONSTRAINT chk_transactions_amount
    CHECK (
(transaction_type = 'DEPOSIT' AND amount > 0)
    OR
(transaction_type = 'WITHDRAWAL' AND amount < 0)
    ),

    CONSTRAINT chk_transactions_balance
    CHECK (balance >= 0),

    CONSTRAINT chk_transactions_sequence
    CHECK (sequence_number > 0)
    );

CREATE INDEX IF NOT EXISTS idx_transactions_account_date
    ON transactions (account_id, transaction_date);

COMMIT;

USE banking_db;

DROP TABLE transactions;
DROP TABLE accounts;
DROP TABLE customers;

CREATE TABLE IF NOT EXISTS customers (
	customer_id INT PRIMARY KEY,
    customer_name VARCHAR(100),
    email VARCHAR(100) UNIQUE,
    phone VARCHAR(15)
);

CREATE TABLE IF NOT EXISTS accounts (
	account_number BIGINT PRIMARY KEY,
	customer_id INT,
    account_type VARCHAR(10),
    balance DECIMAL(12,2) DEFAULT 0.0,
    created_date DATE DEFAULT (CURRENT_DATE),
    CONSTRAINT fk_customer_id FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON UPDATE CASCADE,
    CONSTRAINT chk_account_type CHECK (account_type IN ('Savings', 'Current'))
);

CREATE TABLE IF NOT EXISTS transactions (
	transaction_id INT PRIMARY KEY,
    account_number BIGINT,
    transaction_type VARCHAR(20),
    amount DECIMAL(12,2),
    transaction_reference VARCHAR(50) DEFAULT NULL,
    transaction_date TIMESTAMP DEFAULT (CURRENT_TIMESTAMP),
    CONSTRAINT fk_account_number FOREIGN KEY (account_number) REFERENCES accounts(account_number) ON UPDATE CASCADE,
    CONSTRAINT chk_transaction_type CHECK (transaction_type IN ('Deposit', 'Withdraw', 'Transfer')),
    CONSTRAINT chk_amount_positive CHECK (amount > 0)
)





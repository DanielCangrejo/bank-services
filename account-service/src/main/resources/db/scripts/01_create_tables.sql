CREATE TABLE accounts
(
    id              SERIAL PRIMARY KEY,
    account_number  VARCHAR(20)    UNIQUE NOT NULL,
    account_type    VARCHAR(20)    NOT NULL, -- AHORRO / CORRIENTE
    initial_balance NUMERIC(15, 2) NOT NULL,
    current_balance NUMERIC(15, 2) NOT NULL,
    status          BOOLEAN        NOT NULL DEFAULT TRUE,
    client_id       INTEGER        NOT NULL,
    created_at      TIMESTAMP               DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE transactions
(
    id               SERIAL PRIMARY KEY,
    transaction_date TIMESTAMP               DEFAULT CURRENT_TIMESTAMP,
    transaction_type VARCHAR(20)    NOT NULL, -- DEPOSIT / WITHDRAW
    amount           NUMERIC(15, 2) NOT NULL,
    balance_before   NUMERIC(15, 2) NOT NULL,
    balance_after    NUMERIC(15, 2) NOT NULL,
    account_id       INTEGER        NOT NULL,
    status           BOOLEAN        NOT NULL DEFAULT TRUE,

    CONSTRAINT fk_transaction_account
        FOREIGN KEY (account_id)
            REFERENCES accounts (id)
            ON DELETE CASCADE
);

CREATE INDEX idx_account_number ON accounts (account_number);
CREATE INDEX idx_transaction_date ON transactions (transaction_date);
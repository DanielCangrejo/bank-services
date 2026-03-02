CREATE TABLE IF NOT EXISTS clients (
    id         BIGSERIAL    PRIMARY KEY,
    name       VARCHAR(150) NOT NULL,
    address    VARCHAR(200),
    phone      VARCHAR(20),
    password   VARCHAR(255) NOT NULL,
    status     BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP             DEFAULT CURRENT_TIMESTAMP
);

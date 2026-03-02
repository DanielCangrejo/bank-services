-- 'customerdb' is already created by the POSTGRES_DB environment variable.
-- This script creates the second database for account-service.

CREATE DATABASE accountdb;
GRANT ALL PRIVILEGES ON DATABASE accountdb TO bankuser;

ALTER TABLE employees
    ADD COLUMN keycloak_user_id VARCHAR(255) UNIQUE,
    ADD COLUMN account_status VARCHAR(30)
        NOT NULL DEFAULT 'NOT_CREATED';
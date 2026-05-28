CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    login VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'USER')),
    email VARCHAR(255),
    phone VARCHAR(30),
    telegram_chat_id VARCHAR(100),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX only_one_admin
ON users (role)
WHERE role = 'ADMIN';


CREATE TABLE otp_config (
    id SMALLINT PRIMARY KEY CHECK (id = 1),
    code_length INT NOT NULL CHECK (code_length BETWEEN 4 AND 10),
    lifetime_seconds INT NOT NULL CHECK (lifetime_seconds > 0),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO otp_config (id, code_length, lifetime_seconds)
VALUES (1, 6, 300);


CREATE TABLE otp_codes (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    operation_id VARCHAR(255) NOT NULL,
    code_hash VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'EXPIRED', 'USED')),
    delivery_channel VARCHAR(20) NOT NULL CHECK (delivery_channel IN ('SMS', 'EMAIL', 'TELEGRAM', 'FILE')),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP
);

CREATE INDEX idx_otp_codes_user_operation_status
ON otp_codes (user_id, operation_id, status);

CREATE INDEX idx_otp_codes_expires_at
ON otp_codes (expires_at);
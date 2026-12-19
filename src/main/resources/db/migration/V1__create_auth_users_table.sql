CREATE TABLE IF NOT EXISTS auth_users (
    id            UUID                     PRIMARY KEY,
    name          VARCHAR(120)             NOT NULL,
    email         VARCHAR(255)             NOT NULL,
    password_hash VARCHAR(255)             NOT NULL,
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT uk_auth_users_email UNIQUE (email)
);

CREATE INDEX IF NOT EXISTS idx_auth_users_email ON auth_users (email);

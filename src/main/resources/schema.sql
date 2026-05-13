
DROP TABLE IF EXISTS users;

CREATE TABLE users (
    id          UUID            NOT NULL DEFAULT RANDOM_UUID(),
    username    VARCHAR(50)     NOT NULL,
    email       VARCHAR(100)    NOT NULL,

    -- Contraseña: SIEMPRE almacenada como hash BCrypt ($2a$12$...)
    -- Longitud 255 es suficiente para cualquier hash BCrypt válido
    -- NUNCA se almacena texto plano aquí (garantizado por UserService)
    password    VARCHAR(255)    NOT NULL,
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP(),

    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email)
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);

CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);

DROP TABLE IF EXISTS users;

-- =============================================================================
-- Tabla principal de usuarios
-- =============================================================================
CREATE TABLE users (
    -- Identificador único universal (UUID generado por la aplicación)
    id          UUID            NOT NULL DEFAULT RANDOM_UUID(),

    -- Nombre de usuario: único, normalizado a minúsculas en la capa de servicio
    username    VARCHAR(50)     NOT NULL,

    -- Email: único, normalizado a minúsculas en la capa de servicio
    email       VARCHAR(100)    NOT NULL,

    -- Contraseña: SIEMPRE almacenada como hash BCrypt ($2a$12$...)
    -- Longitud 255 es suficiente para cualquier hash BCrypt válido
    -- NUNCA se almacena texto plano aquí (garantizado por UserService)
    password    VARCHAR(255)    NOT NULL,

    -- Fecha y hora de creación del registro (UTC, seteada por @PrePersist)
    created_at  TIMESTAMP       NOT NULL DEFAULT CURRENT_TIMESTAMP(),

    -- Clave primaria
    CONSTRAINT pk_users PRIMARY KEY (id),

    -- Restricciones de unicidad
    CONSTRAINT uq_users_username UNIQUE (username),
    CONSTRAINT uq_users_email    UNIQUE (email)
);

-- =============================================================================
-- Índices para mejorar performance en las consultas de autenticación
-- =============================================================================

-- Índice en username: usado en cada login (findByUsername)
CREATE INDEX IF NOT EXISTS idx_users_username ON users (username);

-- Índice en email: usado en el registro para verificar duplicados
CREATE INDEX IF NOT EXISTS idx_users_email ON users (email);
-- RF14: refresh token guardado no servidor para permitir logout (revogação).
-- Guarda só o HASH (SHA-256) do token: quem rouba o dump do banco não consegue usar os tokens.
CREATE TABLE refresh_token
(
    id             BIGSERIAL PRIMARY KEY,
    -- ON DELETE CASCADE: se o usuário for apagado, os tokens dele vão junto
    id_usuario     UUID        NOT NULL REFERENCES usuario (id) ON DELETE CASCADE,
    hash_token     VARCHAR(44) NOT NULL UNIQUE,
    data_expiracao TIMESTAMP   NOT NULL,
    -- NULL = ativo; preenchido = revogado (logout ou rotação) e quando
    revogado_em    TIMESTAMP
);

-- usado no "revogar todos os tokens do usuário" (detecção de token roubado)
CREATE INDEX idx_refresh_token_usuario ON refresh_token (id_usuario);

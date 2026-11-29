CREATE TABLE plano_contas (
    id BIGSERIAL PRIMARY KEY,
    empresa_id BIGINT NOT NULL,
    codigo VARCHAR(30) NOT NULL,
    nome VARCHAR(150) NOT NULL,
    grupo VARCHAR(30) NOT NULL,
    subgrupo VARCHAR(100),
    tipo VARCHAR(20) NOT NULL,
    natureza VARCHAR(20) NOT NULL,
    saldo_inicial NUMERIC(15, 2) NOT NULL DEFAULT 0.00,

    CONSTRAINT fk_plano_contas_empresa
        FOREIGN KEY (empresa_id) REFERENCES empresas (id) ON DELETE CASCADE,
    CONSTRAINT uk_plano_contas_empresa_codigo
        UNIQUE (empresa_id, codigo)
);

CREATE INDEX idx_plano_contas_empresa_id ON plano_contas (empresa_id);
CREATE TABLE empresas (
    id BIGSERIAL PRIMARY KEY,
    razao_social VARCHAR(200) NOT NULL,
    nome_fantasia VARCHAR(200),
    cnpj VARCHAR(14) NOT NULL,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_empresas_cnpj UNIQUE (cnpj),
    CONSTRAINT ck_empresas_cnpj_formato CHECK (cnpj ~ '^[A-Z0-9]{14}$')
);
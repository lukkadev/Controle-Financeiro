-- ============================================================
-- Script de criação do banco de dados - Controle Financeiro
-- Banco: PostgreSQL
-- Observação: a aplicação usa Hibernate com ddl-auto=update e
-- cria as tabelas automaticamente. Este script serve como
-- referência e para criação manual quando desejado.
-- ============================================================

-- Tabela de usuários
CREATE TABLE IF NOT EXISTS usuarios (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(120) NOT NULL,
    email       VARCHAR(150) NOT NULL,
    senha       VARCHAR(255) NOT NULL,
    criado_em   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_usuario_email UNIQUE (email)
);

-- Tabela de categorias
CREATE TABLE IF NOT EXISTS categorias (
    id          BIGSERIAL PRIMARY KEY,
    nome        VARCHAR(80) NOT NULL,
    tipo        VARCHAR(10) NOT NULL CHECK (tipo IN ('RECEITA', 'DESPESA')),
    cor         VARCHAR(7) NOT NULL,
    usuario_id  BIGINT NOT NULL,
    CONSTRAINT fk_categoria_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
);

-- Tabela de receitas
CREATE TABLE IF NOT EXISTS receitas (
    id           BIGSERIAL PRIMARY KEY,
    descricao    VARCHAR(150) NOT NULL,
    valor        NUMERIC(15, 2) NOT NULL CHECK (valor > 0),
    data         DATE NOT NULL,
    categoria_id BIGINT NOT NULL,
    usuario_id   BIGINT NOT NULL,
    CONSTRAINT fk_receita_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias (id),
    CONSTRAINT fk_receita_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
);

-- Tabela de despesas
CREATE TABLE IF NOT EXISTS despesas (
    id           BIGSERIAL PRIMARY KEY,
    descricao    VARCHAR(150) NOT NULL,
    valor        NUMERIC(15, 2) NOT NULL CHECK (valor > 0),
    data         DATE NOT NULL,
    categoria_id BIGINT NOT NULL,
    usuario_id   BIGINT NOT NULL,
    CONSTRAINT fk_despesa_categoria FOREIGN KEY (categoria_id)
        REFERENCES categorias (id),
    CONSTRAINT fk_despesa_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
);

-- Tabela de metas financeiras
CREATE TABLE IF NOT EXISTS metas_financeiras (
    id            BIGSERIAL PRIMARY KEY,
    descricao     VARCHAR(150) NOT NULL,
    valor_meta    NUMERIC(15, 2) NOT NULL CHECK (valor_meta > 0),
    valor_atual   NUMERIC(15, 2) NOT NULL CHECK (valor_atual >= 0),
    data_inicial  DATE NOT NULL,
    data_final    DATE NOT NULL,
    usuario_id    BIGINT NOT NULL,
    CONSTRAINT fk_meta_usuario FOREIGN KEY (usuario_id)
        REFERENCES usuarios (id) ON DELETE CASCADE
);

-- Índices para consultas frequentes
CREATE INDEX IF NOT EXISTS idx_categorias_usuario ON categorias (usuario_id);
CREATE INDEX IF NOT EXISTS idx_receitas_usuario_data ON receitas (usuario_id, data);
CREATE INDEX IF NOT EXISTS idx_despesas_usuario_data ON despesas (usuario_id, data);
CREATE INDEX IF NOT EXISTS idx_metas_usuario ON metas_financeiras (usuario_id);

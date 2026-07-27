-- ============================================================
-- Dados de exemplo (seed) - Controle Financeiro
-- ------------------------------------------------------------
-- Usuário de demonstração:
--   E-mail: demo@financas.com
--   Senha:  senha123   (hash BCrypt já aplicado abaixo)
--
-- Execute este script APÓS a criação das tabelas, apenas se
-- desejar popular o banco com dados de demonstração.
-- ============================================================

-- Usuário demo
INSERT INTO usuarios (nome, email, senha, criado_em)
VALUES ('Usuário Demonstração', 'demo@financas.com',
        '$2b$10$5y.8ADCpQYV9AgcfVnZBquiSIfXeAjz9C.SSb6gX117xyBKjV0sjq',
        CURRENT_TIMESTAMP)
ON CONFLICT (email) DO NOTHING;

-- Categorias (assumindo usuario_id = 1)
INSERT INTO categorias (nome, tipo, cor, usuario_id) VALUES
    ('Salário',       'RECEITA', '#4E79A7', 1),
    ('Freelance',     'RECEITA', '#59A14F', 1),
    ('Investimentos', 'RECEITA', '#76B7B2', 1),
    ('Alimentação',   'DESPESA', '#E15759', 1),
    ('Moradia',       'DESPESA', '#F28E2B', 1),
    ('Transporte',    'DESPESA', '#EDC948', 1),
    ('Lazer',         'DESPESA', '#B07AA1', 1),
    ('Saúde',         'DESPESA', '#FF9DA7', 1);

-- Receitas dos últimos meses
INSERT INTO receitas (descricao, valor, data, categoria_id, usuario_id) VALUES
    ('Salário mensal',        6500.00, CURRENT_DATE - INTERVAL '2 month', 1, 1),
    ('Projeto site cliente',  1800.00, CURRENT_DATE - INTERVAL '2 month', 2, 1),
    ('Salário mensal',        6500.00, CURRENT_DATE - INTERVAL '1 month', 1, 1),
    ('Dividendos',             320.00, CURRENT_DATE - INTERVAL '1 month', 3, 1),
    ('Salário mensal',        6500.00, CURRENT_DATE, 1, 1),
    ('Consultoria pontual',    950.00, CURRENT_DATE, 2, 1);

-- Despesas dos últimos meses
INSERT INTO despesas (descricao, valor, data, categoria_id, usuario_id) VALUES
    ('Aluguel',               1900.00, CURRENT_DATE - INTERVAL '2 month', 5, 1),
    ('Mercado do mês',         820.00, CURRENT_DATE - INTERVAL '2 month', 4, 1),
    ('Combustível',            380.00, CURRENT_DATE - INTERVAL '2 month', 6, 1),
    ('Aluguel',               1900.00, CURRENT_DATE - INTERVAL '1 month', 5, 1),
    ('Mercado do mês',         760.00, CURRENT_DATE - INTERVAL '1 month', 4, 1),
    ('Cinema e streaming',     140.00, CURRENT_DATE - INTERVAL '1 month', 7, 1),
    ('Aluguel',               1900.00, CURRENT_DATE, 5, 1),
    ('Mercado da semana',      430.00, CURRENT_DATE, 4, 1),
    ('Uber e transporte',      210.00, CURRENT_DATE, 6, 1),
    ('Consulta médica',        280.00, CURRENT_DATE, 8, 1);

-- Metas financeiras
INSERT INTO metas_financeiras (descricao, valor_meta, valor_atual, data_inicial, data_final, usuario_id) VALUES
    ('Reserva de emergência', 20000.00, 12500.00, CURRENT_DATE - INTERVAL '6 month', CURRENT_DATE + INTERVAL '6 month', 1),
    ('Viagem de férias',       8000.00,  3200.00, CURRENT_DATE - INTERVAL '2 month', CURRENT_DATE + INTERVAL '8 month', 1),
    ('Trocar de notebook',     6000.00,  6000.00, CURRENT_DATE - INTERVAL '4 month', CURRENT_DATE,                     1);

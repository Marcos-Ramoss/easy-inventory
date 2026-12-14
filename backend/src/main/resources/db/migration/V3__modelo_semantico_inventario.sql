-- Reestruturação para o modelo semântico de inventário físico

DROP TABLE IF EXISTS auditoria CASCADE;
DROP TABLE IF EXISTS ocorrencias CASCADE;
DROP TABLE IF EXISTS contagem_movimentos CASCADE;
DROP TABLE IF EXISTS contagem_itens CASCADE;
DROP TABLE IF EXISTS atribuicoes CASCADE;
DROP TABLE IF EXISTS contagens CASCADE;
DROP TABLE IF EXISTS inventario_itens CASCADE;
DROP TABLE IF EXISTS importacoes CASCADE;
DROP TABLE IF EXISTS inventarios CASCADE;
DROP TABLE IF EXISTS produto_codigos CASCADE;
DROP TABLE IF EXISTS produtos CASCADE;
DROP TABLE IF EXISTS locais_estoque CASCADE;
DROP TABLE IF EXISTS estoques CASCADE;
DROP TABLE IF EXISTS empresa_usuarios CASCADE;
DROP TABLE IF EXISTS empresas CASCADE;
DROP TABLE IF EXISTS usuarios CASCADE;

CREATE TABLE cliente (
    id UUID PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    cnpj VARCHAR(30),
    status VARCHAR(30) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE usuario (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL REFERENCES cliente(id),
    cpf VARCHAR(20),
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    criado_por UUID,
    alterado_em TIMESTAMP WITH TIME ZONE,
    alterado_por UUID
);

CREATE TABLE inventario (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL REFERENCES cliente(id),
    usuario_id UUID NOT NULL REFERENCES usuario(id),
    descricao VARCHAR(200) NOT NULL,
    data DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    liberado_em TIMESTAMP WITH TIME ZONE,
    finalizado_em TIMESTAMP WITH TIME ZONE
);

CREATE TABLE item_inventario (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventario(id),
    codigo VARCHAR(80) NOT NULL,
    sku VARCHAR(80),
    nome VARCHAR(200) NOT NULL,
    quantidade_sistema INTEGER NOT NULL CHECK (quantidade_sistema >= 0),
    unidade_medida VARCHAR(20),
    endereco VARCHAR(100),
    linha INTEGER NOT NULL,
    quantidade_validada INTEGER,
    rodada_validacao SMALLINT,
    status VARCHAR(30) NOT NULL
);

CREATE TABLE contagem_rodada (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventario(id),
    numero_contagem SMALLINT NOT NULL CHECK (numero_contagem BETWEEN 1 AND 3),
    fechada BOOLEAN NOT NULL DEFAULT FALSE,
    aberta_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    fechada_em TIMESTAMP WITH TIME ZONE,
    fechada_por UUID REFERENCES usuario(id),
    CONSTRAINT uk_rodada_inventario_numero UNIQUE (inventario_id, numero_contagem)
);

CREATE TABLE contagem_operador (
    id UUID PRIMARY KEY,
    rodada_id UUID NOT NULL REFERENCES contagem_rodada(id),
    usuario_id UUID NOT NULL REFERENCES usuario(id),
    finalizada BOOLEAN NOT NULL DEFAULT FALSE,
    finalizada_em TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uk_operador_rodada UNIQUE (rodada_id, usuario_id)
);

CREATE TABLE contagem (
    id UUID PRIMARY KEY,
    item_inventario_id UUID NOT NULL REFERENCES item_inventario(id),
    inventario_id UUID NOT NULL REFERENCES inventario(id),
    rodada_id UUID NOT NULL REFERENCES contagem_rodada(id),
    numero_contagem SMALLINT NOT NULL CHECK (numero_contagem BETWEEN 1 AND 3),
    quantidade INTEGER CHECK (quantidade IS NULL OR quantidade >= 0),
    usuario_id UUID REFERENCES usuario(id),
    data_hora TIMESTAMP WITH TIME ZONE,
    observacao VARCHAR(255),
    status VARCHAR(30) NOT NULL,
    evento_cliente_id UUID,
    versao BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_contagem_rodada_item_usuario UNIQUE (rodada_id, item_inventario_id, usuario_id)
);

CREATE TABLE ocorrencia (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventario(id),
    item_inventario_id UUID REFERENCES item_inventario(id),
    tipo VARCHAR(40) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade >= 0),
    justificativa VARCHAR(500),
    resolvido_por UUID REFERENCES usuario(id),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_item_inventario_inv_status ON item_inventario (inventario_id, status);
CREATE INDEX idx_contagem_rodada_usuario ON contagem (rodada_id, usuario_id);

-- Seed inicial (senha padrão: Easy@123)
INSERT INTO cliente (id, nome, cnpj, status)
VALUES ('11111111-1111-1111-1111-111111111111', 'Cliente Demonstração', '00.000.000/0001-00', 'ATIVO');

INSERT INTO usuario (id, cliente_id, nome, email, senha_hash, perfil, status)
VALUES
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa1', '11111111-1111-1111-1111-111111111111', 'Administrador', 'admin@easyinventory.com', '$2a$10$YgM1qPateHvT7v6f2hFW1.GjTm/j7mmYKs0cVglABFmAKaJmSR6Cm', 'ADMIN', 'ATIVO'),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa2', '11111111-1111-1111-1111-111111111111', 'Supervisor', 'supervisor@easyinventory.com', '$2a$10$YgM1qPateHvT7v6f2hFW1.GjTm/j7mmYKs0cVglABFmAKaJmSR6Cm', 'SUPERVISOR', 'ATIVO'),
    ('aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaa3', '11111111-1111-1111-1111-111111111111', 'Operador', 'operador@easyinventory.com', '$2a$10$YgM1qPateHvT7v6f2hFW1.GjTm/j7mmYKs0cVglABFmAKaJmSR6Cm', 'OPERADOR', 'ATIVO');

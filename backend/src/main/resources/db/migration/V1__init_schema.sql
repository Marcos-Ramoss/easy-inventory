CREATE TABLE empresas (
    id UUID PRIMARY KEY,
    nome VARCHAR(150) NOT NULL,
    documento VARCHAR(30),
    status VARCHAR(30) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE usuarios (
    id UUID PRIMARY KEY,
    nome VARCHAR(120) NOT NULL,
    email VARCHAR(160) NOT NULL UNIQUE,
    senha_hash VARCHAR(255) NOT NULL,
    perfil VARCHAR(30) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ATIVO',
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE empresa_usuarios (
    id UUID PRIMARY KEY,
    empresa_id UUID NOT NULL REFERENCES empresas(id),
    usuario_id UUID NOT NULL REFERENCES usuarios(id),
    perfil VARCHAR(30) NOT NULL,
    CONSTRAINT uk_empresa_usuario UNIQUE (empresa_id, usuario_id)
);

CREATE TABLE estoques (
    id UUID PRIMARY KEY,
    empresa_id UUID NOT NULL REFERENCES empresas(id),
    nome VARCHAR(120) NOT NULL,
    endereco VARCHAR(255)
);

CREATE TABLE locais_estoque (
    id UUID PRIMARY KEY,
    estoque_id UUID NOT NULL REFERENCES estoques(id),
    codigo VARCHAR(60) NOT NULL,
    descricao VARCHAR(150),
    CONSTRAINT uk_local_estoque_codigo UNIQUE (estoque_id, codigo)
);

CREATE TABLE produtos (
    id UUID PRIMARY KEY,
    empresa_id UUID NOT NULL REFERENCES empresas(id),
    sku VARCHAR(80),
    descricao VARCHAR(200) NOT NULL,
    status VARCHAR(30) NOT NULL DEFAULT 'ATIVO'
);

CREATE TABLE produto_codigos (
    id UUID PRIMARY KEY,
    produto_id UUID NOT NULL REFERENCES produtos(id),
    empresa_id UUID NOT NULL REFERENCES empresas(id),
    codigo_barras VARCHAR(80) NOT NULL,
    CONSTRAINT uk_empresa_codigo_barras UNIQUE (empresa_id, codigo_barras)
);

CREATE TABLE inventarios (
    id UUID PRIMARY KEY,
    empresa_id UUID NOT NULL REFERENCES empresas(id),
    estoque_id UUID NOT NULL REFERENCES estoques(id),
    descricao VARCHAR(200) NOT NULL,
    data_referencia DATE NOT NULL,
    status VARCHAR(30) NOT NULL,
    criado_por UUID NOT NULL REFERENCES usuarios(id),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    publicado_em TIMESTAMP WITH TIME ZONE,
    encerrado_em TIMESTAMP WITH TIME ZONE
);

CREATE TABLE importacoes (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventarios(id),
    arquivo_path VARCHAR(500) NOT NULL,
    hash_arquivo VARCHAR(128) NOT NULL,
    status VARCHAR(30) NOT NULL,
    total_linhas INTEGER NOT NULL DEFAULT 0,
    erros_json TEXT,
    criado_por UUID NOT NULL REFERENCES usuarios(id),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE inventario_itens (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventarios(id),
    produto_id UUID NOT NULL REFERENCES produtos(id),
    local_id UUID REFERENCES locais_estoque(id),
    descricao_snapshot VARCHAR(200) NOT NULL,
    quantidade_original INTEGER NOT NULL CHECK (quantidade_original >= 0),
    quantidade_validada INTEGER,
    etapa_atual SMALLINT,
    etapa_validacao SMALLINT,
    status VARCHAR(30) NOT NULL,
    validado_em TIMESTAMP WITH TIME ZONE,
    validado_por UUID REFERENCES usuarios(id)
);

CREATE TABLE contagens (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventarios(id),
    numero_etapa SMALLINT NOT NULL CHECK (numero_etapa BETWEEN 1 AND 3),
    status VARCHAR(30) NOT NULL,
    iniciado_em TIMESTAMP WITH TIME ZONE,
    encerrado_em TIMESTAMP WITH TIME ZONE,
    encerrado_por UUID REFERENCES usuarios(id),
    CONSTRAINT uk_contagem_inventario_etapa UNIQUE (inventario_id, numero_etapa)
);

CREATE TABLE atribuicoes (
    id UUID PRIMARY KEY,
    contagem_id UUID NOT NULL REFERENCES contagens(id),
    usuario_id UUID NOT NULL REFERENCES usuarios(id),
    local_id UUID REFERENCES locais_estoque(id),
    status VARCHAR(30) NOT NULL
);

CREATE TABLE contagem_itens (
    id UUID PRIMARY KEY,
    contagem_id UUID NOT NULL REFERENCES contagens(id),
    inventario_item_id UUID NOT NULL REFERENCES inventario_itens(id),
    atribuicao_id UUID REFERENCES atribuicoes(id),
    quantidade_contada INTEGER CHECK (quantidade_contada IS NULL OR quantidade_contada >= 0),
    contado_por UUID REFERENCES usuarios(id),
    contado_em TIMESTAMP WITH TIME ZONE,
    status VARCHAR(30) NOT NULL,
    versao BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uk_contagem_item_rodada UNIQUE (contagem_id, inventario_item_id)
);

CREATE TABLE contagem_movimentos (
    id UUID PRIMARY KEY,
    contagem_item_id UUID NOT NULL REFERENCES contagem_itens(id),
    evento_cliente_id UUID NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    quantidade_delta INTEGER NOT NULL,
    quantidade_anterior INTEGER,
    quantidade_nova INTEGER NOT NULL CHECK (quantidade_nova >= 0),
    origem VARCHAR(30) NOT NULL,
    motivo VARCHAR(255),
    usuario_id UUID NOT NULL REFERENCES usuarios(id),
    ocorrido_em TIMESTAMP WITH TIME ZONE NOT NULL,
    recebido_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_movimento_evento_cliente UNIQUE (contagem_item_id, evento_cliente_id)
);

CREATE TABLE ocorrencias (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventarios(id),
    inventario_item_id UUID REFERENCES inventario_itens(id),
    codigo_informado VARCHAR(80),
    tipo VARCHAR(40) NOT NULL,
    quantidade INTEGER NOT NULL CHECK (quantidade >= 0),
    status VARCHAR(30) NOT NULL,
    justificativa VARCHAR(500),
    resolvido_por UUID REFERENCES usuarios(id),
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolvido_em TIMESTAMP WITH TIME ZONE
);

CREATE TABLE auditoria (
    id UUID PRIMARY KEY,
    empresa_id UUID NOT NULL REFERENCES empresas(id),
    usuario_id UUID REFERENCES usuarios(id),
    inventario_id UUID REFERENCES inventarios(id),
    entidade VARCHAR(80) NOT NULL,
    entidade_id UUID NOT NULL,
    acao VARCHAR(80) NOT NULL,
    detalhes TEXT,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_inventario_itens_inv_status ON inventario_itens (inventario_id, status);
CREATE INDEX idx_contagem_itens_atribuicao ON contagem_itens (atribuicao_id, status);
CREATE INDEX idx_auditoria_empresa_data ON auditoria (empresa_id, criado_em);

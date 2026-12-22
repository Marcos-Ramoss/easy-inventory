CREATE TABLE contagem_movimento (
    id UUID PRIMARY KEY,
    inventario_id UUID NOT NULL REFERENCES inventario(id),
    rodada_id UUID NOT NULL REFERENCES contagem_rodada(id),
    item_inventario_id UUID NOT NULL REFERENCES item_inventario(id),
    contagem_id UUID NOT NULL REFERENCES contagem(id),
    numero_contagem SMALLINT NOT NULL,
    usuario_id UUID NOT NULL REFERENCES usuario(id),
    tipo_movimento VARCHAR(30) NOT NULL,
    quantidade_anterior INTEGER,
    quantidade_informada INTEGER NOT NULL,
    quantidade_nova INTEGER NOT NULL,
    observacao VARCHAR(255),
    evento_cliente_id UUID NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_contagem_mov_item ON contagem_movimento (inventario_id, item_inventario_id, criado_em);

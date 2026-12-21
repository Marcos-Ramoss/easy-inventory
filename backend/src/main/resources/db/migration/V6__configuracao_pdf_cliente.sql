CREATE TABLE configuracao_pdf_cliente (
    id UUID PRIMARY KEY,
    cliente_id UUID NOT NULL UNIQUE REFERENCES cliente(id),
    cor_primaria VARCHAR(20) NOT NULL DEFAULT '#1E3A8A',
    titulo_relatorio VARCHAR(120) NOT NULL DEFAULT 'Relatório de Inventário Físico',
    subtitulo_relatorio VARCHAR(180),
    texto_rodape VARCHAR(180),
    assinatura_1_label VARCHAR(80) NOT NULL DEFAULT 'Gerente Responsável',
    assinatura_2_label VARCHAR(80) NOT NULL DEFAULT 'Auditor / Conferente',
    exibir_divergencias BOOLEAN NOT NULL DEFAULT TRUE,
    logo_base64 TEXT,
    atualizado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    atualizado_por UUID
);

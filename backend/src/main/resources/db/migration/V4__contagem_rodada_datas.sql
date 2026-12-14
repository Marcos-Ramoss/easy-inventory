-- Alinhamento da tabela contagem_rodada com data_hora_inicio e data_hora_fim

ALTER TABLE contagem_rodada RENAME COLUMN aberta_em TO data_hora_inicio;
ALTER TABLE contagem_rodada RENAME COLUMN fechada_em TO data_hora_fim;

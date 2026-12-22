package com.easyinventory.inventario.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.OffsetDateTime;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class HistoricoMovimentoItemResult {
    private final UUID id;
    private final Short numeroContagem;
    private final String operadorNome;
    private final String tipoMovimento;
    private final Integer quantidadeAnterior;
    private final Integer quantidadeInformada;
    private final Integer quantidadeNova;
    private final String origem;
    private final OffsetDateTime criadoEm;
}

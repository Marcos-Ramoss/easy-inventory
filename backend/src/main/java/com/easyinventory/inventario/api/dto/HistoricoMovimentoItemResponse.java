package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class HistoricoMovimentoItemResponse {
    private UUID id;
    private Short numeroContagem;
    private String operadorNome;
    private String tipoMovimento;
    private Integer quantidadeAnterior;
    private Integer quantidadeInformada;
    private Integer quantidadeNova;
    private String origem;
    private OffsetDateTime criadoEm;
}

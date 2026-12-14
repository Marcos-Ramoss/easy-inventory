package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MinhaContagemResponse {
    private UUID rodadaId;
    private UUID inventarioId;
    private String inventarioDescricao;
    private short numeroContagem;
    private boolean rodadaFechada;
    private boolean minhaContagemFinalizada;
    private long totalItens;
    private long itensContados;
}

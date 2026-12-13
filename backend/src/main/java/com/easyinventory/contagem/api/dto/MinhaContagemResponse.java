package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class MinhaContagemResponse {
    private UUID contagemId;
    private UUID atribuicaoId;
    private UUID inventarioId;
    private String inventarioDescricao;
    private short numeroEtapa;
    private String statusContagem;
    private long totalItens;
    private long itensContados;
}

package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContagemEtapaResumoResponse {
    private UUID contagemId;
    private UUID inventarioId;
    private short numeroEtapa;
    private String status;
    private int totalItens;
    private int itensContados;
    private int itensAtribuidos;
}

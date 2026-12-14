package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ContagemEtapaResumoResponse {
    private UUID rodadaId;
    private UUID inventarioId;
    private short numeroContagem;
    private boolean fechada;
    private int totalItens;
    private int itensContados;
    private int itensAtribuidos;
}

package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FinalizarContagemResponse {
    private UUID contagemId;
    private short etapaFinalizada;
    private int itensValidados;
    private int itensEnviadosRecontagem;
    private int itensAnaliseSupervisor;
    private Short proximaEtapaCriada;
}

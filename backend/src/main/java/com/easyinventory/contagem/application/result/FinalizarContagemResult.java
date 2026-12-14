package com.easyinventory.contagem.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class FinalizarContagemResult {
    private final UUID rodadaId;
    private final short numeroContagem;
    private final int itensValidados;
    private final int itensParaRecontagem;
    private final int itensAnaliseSupervisor;
    private final Short proximaRodada;
}

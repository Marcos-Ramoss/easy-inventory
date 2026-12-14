package com.easyinventory.relatorio.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class DashboardResumoResult {
    private final UUID clienteId;
    private final int inventariosAtivos;
    private final int inventariosFinalizados;
    private final int totalItensPrevistos;
    private final int itensValidados;
    private final int itensPendentes;
    private final int totalFaltas;
    private final int totalSobras;
    private final int progressoPercentual;
    private final int acuracidadePercentual;
    private final List<ItemDashboardResumoResult> itensRecentes;
}

package com.easyinventory.contagem.api.dto;

import java.util.UUID;

public record MinhaContagemResponse(
        UUID contagemId,
        UUID atribuicaoId,
        UUID inventarioId,
        String inventarioDescricao,
        short numeroEtapa,
        String statusContagem,
        long totalItens,
        long itensContados
) {}

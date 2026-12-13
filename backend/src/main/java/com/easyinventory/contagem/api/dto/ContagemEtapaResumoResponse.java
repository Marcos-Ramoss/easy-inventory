package com.easyinventory.contagem.api.dto;

import java.util.UUID;

public record ContagemEtapaResumoResponse(
        UUID contagemId,
        UUID inventarioId,
        short numeroEtapa,
        String status,
        int totalItens,
        int itensContados,
        int itensAtribuidos
) {}

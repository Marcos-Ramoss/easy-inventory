package com.easyinventory.contagem.api.dto;

import java.util.UUID;

public record AtribuicaoResponse(
        UUID id,
        UUID contagemId,
        UUID usuarioId,
        UUID localId,
        String status,
        int totalItensAtribuidos
) {}

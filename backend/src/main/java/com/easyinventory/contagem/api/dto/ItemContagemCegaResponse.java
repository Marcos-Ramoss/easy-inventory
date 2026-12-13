package com.easyinventory.contagem.api.dto;

import java.util.UUID;

/**
 * DTO de contagem cega: propositalmente NAO possui quantidadeOriginal,
 * divergencia ou valores de rodadas anteriores.
 */
public record ItemContagemCegaResponse(
        UUID contagemItemId,
        String codigoBarras,
        String produto,
        String local,
        Integer quantidadeContada,
        String status,
        Long versao
) {}

package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO de contagem cega: propositalmente NAO possui quantidadeOriginal,
 * divergencia ou valores de rodadas anteriores.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemContagemCegaResponse {
    private UUID contagemItemId;
    private String codigoBarras;
    private String produto;
    private String local;
    private Integer quantidadeContada;
    private String status;
    private Long versao;
}

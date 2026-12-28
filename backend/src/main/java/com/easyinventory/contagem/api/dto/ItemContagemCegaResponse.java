package com.easyinventory.contagem.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

/**
 * DTO de contagem cega: propositalmente NAO possui quantidadeSistema,
 * divergencia ou valores de rodadas anteriores.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemContagemCegaResponse {
    private UUID contagemId;
    private String codigo;
    private String nome;
    private String unidadeMedida;
    private String endereco;
    private Integer quantidade;
    private String status;
    private Long versao;
    private boolean disponivel;
}

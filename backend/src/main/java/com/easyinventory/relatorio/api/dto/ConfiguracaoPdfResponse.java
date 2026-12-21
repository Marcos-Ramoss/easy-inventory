package com.easyinventory.relatorio.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConfiguracaoPdfResponse {
    private UUID clienteId;
    private String corPrimaria;
    private String tituloRelatorio;
    private String subtituloRelatorio;
    private String textoRodape;
    private String assinatura1Label;
    private String assinatura2Label;
    private boolean exibirDivergencias;
    private String logoBase64;
}

package com.easyinventory.relatorio.application.command;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class SalvarConfiguracaoPdfCommand {
    private final UUID clienteId;
    private final String corPrimaria;
    private final String tituloRelatorio;
    private final String subtituloRelatorio;
    private final String textoRodape;
    private final String assinatura1Label;
    private final String assinatura2Label;
    private final boolean exibirDivergencias;
    private final String logoBase64;
    private final UUID usuarioId;
}

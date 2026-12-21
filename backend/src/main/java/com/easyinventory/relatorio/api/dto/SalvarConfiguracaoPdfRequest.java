package com.easyinventory.relatorio.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SalvarConfiguracaoPdfRequest {

    @NotBlank(message = "Cor primária é obrigatória.")
    @Size(max = 20)
    private String corPrimaria;

    @NotBlank(message = "Título do relatório é obrigatório.")
    @Size(max = 120)
    private String tituloRelatorio;

    @Size(max = 180)
    private String subtituloRelatorio;

    @Size(max = 180)
    private String textoRodape;

    @NotBlank(message = "Rótulo da 1ª assinatura é obrigatório.")
    @Size(max = 80)
    private String assinatura1Label;

    @NotBlank(message = "Rótulo da 2ª assinatura é obrigatório.")
    @Size(max = 80)
    private String assinatura2Label;

    private boolean exibirDivergencias = true;

    private String logoBase64;
}

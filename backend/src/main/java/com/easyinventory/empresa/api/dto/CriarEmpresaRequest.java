package com.easyinventory.empresa.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarEmpresaRequest(
        @NotBlank(message = "Nome da empresa é obrigatório.")
        @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres.")
        String nome,

        @Size(max = 30, message = "Documento deve ter no máximo 30 caracteres.")
        String documento
) {}

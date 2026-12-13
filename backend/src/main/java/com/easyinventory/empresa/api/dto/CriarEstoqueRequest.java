package com.easyinventory.empresa.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CriarEstoqueRequest(
        @NotBlank(message = "Nome do estoque é obrigatório.")
        @Size(max = 120, message = "Nome do estoque deve ter no máximo 120 caracteres.")
        String nome,

        @Size(max = 255, message = "Endereço deve ter no máximo 255 caracteres.")
        String endereco
) {}

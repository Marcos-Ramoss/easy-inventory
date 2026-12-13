package com.easyinventory.empresa.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CriarEstoqueRequest {

    @NotBlank(message = "Nome do estoque é obrigatório.")
    @Size(max = 120, message = "Nome do estoque deve ter no máximo 120 caracteres.")
    private String nome;

    @Size(max = 255, message = "Endereço deve ter no máximo 255 caracteres.")
    private String endereco;
}

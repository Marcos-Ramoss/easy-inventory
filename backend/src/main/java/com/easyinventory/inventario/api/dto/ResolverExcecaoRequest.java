package com.easyinventory.inventario.api.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResolverExcecaoRequest {

    @NotNull(message = "Quantidade validada é obrigatória.")
    @Min(value = 0, message = "Quantidade validada não pode ser negativa.")
    private Integer quantidadeValidada;

    @NotBlank(message = "Justificativa é obrigatória para aprovar exceção.")
    @Size(max = 500, message = "Justificativa deve ter no máximo 500 caracteres.")
    private String justificativa;
}

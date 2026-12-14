package com.easyinventory.cliente.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtualizarClienteRequest {

    @NotBlank(message = "Nome do cliente é obrigatório.")
    @Size(max = 150, message = "Nome deve ter no máximo 150 caracteres.")
    private String nome;

    @Size(max = 30, message = "CNPJ deve ter no máximo 30 caracteres.")
    private String cnpj;

    @NotBlank(message = "Status é obrigatório.")
    private String status;
}

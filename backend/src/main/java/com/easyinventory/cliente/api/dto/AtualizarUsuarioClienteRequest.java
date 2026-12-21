package com.easyinventory.cliente.api.dto;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AtualizarUsuarioClienteRequest {

    @NotBlank(message = "Nome é obrigatório.")
    @Size(max = 120, message = "Nome deve ter no máximo 120 caracteres.")
    private String nome;

    private String cpf;

    @NotNull(message = "Perfil é obrigatório.")
    private PerfilUsuario perfil;

    @NotBlank(message = "Status é obrigatório.")
    private String status;

    private String novaSenha;
}

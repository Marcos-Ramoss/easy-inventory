package com.easyinventory.cliente.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioClienteResponse {
    private UUID usuarioId;
    private String nome;
    private String cpf;
    private String email;
    private String perfil;
    private String status;
}

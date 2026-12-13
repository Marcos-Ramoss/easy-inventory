package com.easyinventory.empresa.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioEmpresaResponse {
    private UUID usuarioId;
    private String nome;
    private String email;
    private String perfil;
}

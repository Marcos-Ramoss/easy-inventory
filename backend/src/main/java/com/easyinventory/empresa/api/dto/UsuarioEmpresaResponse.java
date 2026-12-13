package com.easyinventory.empresa.api.dto;

import java.util.UUID;

public record UsuarioEmpresaResponse(
        UUID usuarioId,
        String nome,
        String email,
        String perfil
) {}

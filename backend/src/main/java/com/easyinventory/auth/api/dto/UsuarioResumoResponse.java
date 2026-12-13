package com.easyinventory.auth.api.dto;

import java.util.UUID;

public record UsuarioResumoResponse(
        UUID id,
        String nome,
        String email,
        String perfil
) {}

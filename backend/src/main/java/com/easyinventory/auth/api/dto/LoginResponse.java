package com.easyinventory.auth.api.dto;

public record LoginResponse(
        String token,
        String tipo,
        long expiraEmMs,
        UsuarioResumoResponse usuario
) {}

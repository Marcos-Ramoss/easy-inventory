package com.easyinventory.empresa.api.dto;

import java.util.UUID;

public record EstoqueResponse(
        UUID id,
        UUID empresaId,
        String nome,
        String endereco
) {}

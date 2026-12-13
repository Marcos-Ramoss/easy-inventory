package com.easyinventory.empresa.api.dto;

import java.util.UUID;

public record EmpresaResponse(
        UUID id,
        String nome,
        String documento,
        String status
) {}

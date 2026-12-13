package com.easyinventory.empresa.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EstoqueResponse {
    private UUID id;
    private UUID empresaId;
    private String nome;
    private String endereco;
}

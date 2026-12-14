package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InventarioItemResponse {
    private UUID id;
    private String codigo;
    private String sku;
    private String nome;
    private Integer quantidadeSistema;
    private String unidadeMedida;
    private String endereco;
    private Integer linha;
    private Integer quantidadeValidada;
    private Short rodadaValidacao;
    private String status;
}

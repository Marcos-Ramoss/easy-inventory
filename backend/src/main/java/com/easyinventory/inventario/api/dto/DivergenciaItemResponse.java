package com.easyinventory.inventario.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DivergenciaItemResponse {
    private UUID itemId;
    private String codigo;
    private String nome;
    private String unidadeMedida;
    private String endereco;
    private Integer quantidadeSistema;
    private Integer contagem1;
    private String operador1;
    private Integer contagem2;
    private String operador2;
    private Integer contagem3;
    private String operador3;
    private Integer quantidadeValidada;
    private Integer diferenca;
    private Short rodadaValidacao;
    private String status;
}

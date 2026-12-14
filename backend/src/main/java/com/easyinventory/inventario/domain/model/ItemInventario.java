package com.easyinventory.inventario.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "item_inventario")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ItemInventario {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(nullable = false, length = 80)
    private String codigo;

    @Column(length = 80)
    private String sku;

    @Column(nullable = false, length = 200)
    private String nome;

    @Column(name = "quantidade_sistema", nullable = false)
    private Integer quantidadeSistema;

    @Column(name = "unidade_medida", length = 20)
    private String unidadeMedida;

    @Column(length = 100)
    private String endereco;

    @Column(nullable = false)
    private Integer linha;

    @Column(name = "quantidade_validada")
    private Integer quantidadeValidada;

    @Column(name = "rodada_validacao")
    private Short rodadaValidacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusInventarioItem status;

    public ItemInventario(
            UUID id,
            UUID inventarioId,
            String codigo,
            String sku,
            String nome,
            Integer quantidadeSistema,
            String unidadeMedida,
            String endereco,
            Integer linha,
            StatusInventarioItem status
    ) {
        this.id = id;
        this.inventarioId = inventarioId;
        this.codigo = codigo;
        this.sku = sku;
        this.nome = nome;
        this.quantidadeSistema = quantidadeSistema;
        this.unidadeMedida = unidadeMedida;
        this.endereco = endereco;
        this.linha = linha;
        this.status = status;
    }

    public void iniciarPrimeiraRodada() {
        this.status = StatusInventarioItem.EM_CONTAGEM;
    }

    public void validarNaRodada(int quantidade, short numeroContagem) {
        this.quantidadeValidada = quantidade;
        this.rodadaValidacao = numeroContagem;
        this.status = StatusInventarioItem.VALIDADO;
    }

    public void enviarParaRecontagem() {
        this.status = StatusInventarioItem.RECONTAGEM;
    }

    public void enviarParaAnaliseSupervisor() {
        this.status = StatusInventarioItem.ANALISE_SUPERVISOR;
    }
}

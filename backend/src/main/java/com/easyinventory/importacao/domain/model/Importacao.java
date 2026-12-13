package com.easyinventory.importacao.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "importacoes")
public class Importacao {

    @Id
    private UUID id;

    @Column(name = "inventario_id", nullable = false)
    private UUID inventarioId;

    @Column(name = "arquivo_path", nullable = false, length = 500)
    private String arquivoPath;

    @Column(name = "hash_arquivo", nullable = false, length = 128)
    private String hashArquivo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusImportacao status;

    @Column(name = "total_linhas", nullable = false)
    private Integer totalLinhas;

    @Column(name = "erros_json", columnDefinition = "TEXT")
    private String errosJson;

    @Column(name = "criado_por", nullable = false)
    private UUID criadoPor;

    @Column(name = "criado_em", nullable = false)
    private OffsetDateTime criadoEm;

    protected Importacao() {
    }

    public Importacao(
            UUID id,
            UUID inventarioId,
            String arquivoPath,
            String hashArquivo,
            StatusImportacao status,
            Integer totalLinhas,
            String errosJson,
            UUID criadoPor,
            OffsetDateTime criadoEm
    ) {
        this.id = id;
        this.inventarioId = inventarioId;
        this.arquivoPath = arquivoPath;
        this.hashArquivo = hashArquivo;
        this.status = status;
        this.totalLinhas = totalLinhas;
        this.errosJson = errosJson;
        this.criadoPor = criadoPor;
        this.criadoEm = criadoEm;
    }

    public UUID getId() {
        return id;
    }

    public UUID getInventarioId() {
        return inventarioId;
    }

    public String getArquivoPath() {
        return arquivoPath;
    }

    public String getHashArquivo() {
        return hashArquivo;
    }

    public StatusImportacao getStatus() {
        return status;
    }

    public Integer getTotalLinhas() {
        return totalLinhas;
    }

    public String getErrosJson() {
        return errosJson;
    }

    public UUID getCriadoPor() {
        return criadoPor;
    }

    public OffsetDateTime getCriadoEm() {
        return criadoEm;
    }
}

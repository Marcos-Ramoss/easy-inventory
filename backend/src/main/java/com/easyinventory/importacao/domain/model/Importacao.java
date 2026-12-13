package com.easyinventory.importacao.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "importacoes")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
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
}

package com.easyinventory.relatorio.domain.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.UUID;
import java.util.regex.Pattern;

@Entity
@Table(name = "configuracao_pdf_cliente")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ConfiguracaoPdfCliente {

    private static final Pattern COR_HEX_PATTERN = Pattern.compile("^#[0-9A-Fa-f]{6}$");
    public static final String COR_PADRAO = "#1E3A8A";
    public static final String TITULO_PADRAO = "Relatório de Inventário Físico";
    public static final String ASSINATURA_1_PADRAO = "Gerente Responsável";
    public static final String ASSINATURA_2_PADRAO = "Auditor / Conferente";

    @Id
    private UUID id;

    @Column(name = "cliente_id", nullable = false, unique = true)
    private UUID clienteId;

    @Column(name = "cor_primaria", nullable = false, length = 20)
    private String corPrimaria;

    @Column(name = "titulo_relatorio", nullable = false, length = 120)
    private String tituloRelatorio;

    @Column(name = "subtitulo_relatorio", length = 180)
    private String subtituloRelatorio;

    @Column(name = "texto_rodape", length = 180)
    private String textoRodape;

    @Column(name = "assinatura_1_label", nullable = false, length = 80)
    private String assinatura1Label;

    @Column(name = "assinatura_2_label", nullable = false, length = 80)
    private String assinatura2Label;

    @Column(name = "exibir_divergencias", nullable = false)
    private boolean exibirDivergencias;

    @Column(name = "logo_base64", columnDefinition = "TEXT")
    private String logoBase64;

    @Column(name = "atualizado_em", nullable = false)
    private OffsetDateTime atualizadoEm;

    @Column(name = "atualizado_por")
    private UUID atualizadoPor;

    public ConfiguracaoPdfCliente(UUID id, UUID clienteId) {
        this.id = id;
        this.clienteId = clienteId;
        this.corPrimaria = COR_PADRAO;
        this.tituloRelatorio = TITULO_PADRAO;
        this.assinatura1Label = ASSINATURA_1_PADRAO;
        this.assinatura2Label = ASSINATURA_2_PADRAO;
        this.exibirDivergencias = true;
        this.atualizadoEm = OffsetDateTime.now();
    }

    public static ConfiguracaoPdfCliente padrao(UUID clienteId) {
        return new ConfiguracaoPdfCliente(UUID.randomUUID(), clienteId);
    }

    public void atualizar(
            String corPrimaria,
            String tituloRelatorio,
            String subtituloRelatorio,
            String textoRodape,
            String assinatura1Label,
            String assinatura2Label,
            boolean exibirDivergencias,
            String logoBase64,
            UUID atualizadoPor
    ) {
        this.corPrimaria = normalizarCor(corPrimaria);
        this.tituloRelatorio = textoObrigatorio(tituloRelatorio, TITULO_PADRAO);
        this.subtituloRelatorio = textoOpcional(subtituloRelatorio);
        this.textoRodape = textoOpcional(textoRodape);
        this.assinatura1Label = textoObrigatorio(assinatura1Label, ASSINATURA_1_PADRAO);
        this.assinatura2Label = textoObrigatorio(assinatura2Label, ASSINATURA_2_PADRAO);
        this.exibirDivergencias = exibirDivergencias;
        this.logoBase64 = validarLogoBase64(logoBase64);
        this.atualizadoEm = OffsetDateTime.now();
        this.atualizadoPor = atualizadoPor;
    }

    private String normalizarCor(String cor) {
        if (cor == null || cor.isBlank()) {
            return COR_PADRAO;
        }
        String limpa = cor.trim();
        if (!COR_HEX_PATTERN.matcher(limpa).matches()) {
            throw new IllegalArgumentException("Cor primária inválida. Informe no formato hexadecimal #RRGGBB.");
        }
        return limpa.toUpperCase();
    }

    private String textoObrigatorio(String valor, String fallback) {
        return (valor == null || valor.isBlank()) ? fallback : valor.trim();
    }

    private String textoOpcional(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.trim();
    }

    private String validarLogoBase64(String logo) {
        if (logo == null || logo.isBlank()) {
            return null;
        }
        String limpa = logo.trim();
        if (!limpa.startsWith("data:image/png;base64,") && !limpa.startsWith("data:image/jpeg;base64,")) {
            throw new IllegalArgumentException("A logo deve ser uma imagem PNG ou JPEG válida.");
        }
        if (limpa.length() > 1_500_000) {
            throw new IllegalArgumentException("A imagem da logo excede o tamanho máximo permitido (1 MB).");
        }
        return limpa;
    }
}

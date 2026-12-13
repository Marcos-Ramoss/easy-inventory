package com.easyinventory.importacao.infrastructure.leitor;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class ValidadorLinhaPlanilha {

    public static final String COL_CODIGO_BARRAS = "codigo_barras";
    public static final String COL_SKU = "sku";
    public static final String COL_PRODUTO = "produto";
    public static final String COL_QUANTIDADE = "quantidade";
    public static final String COL_LOCAL = "local";

    public Map<String, Integer> mapearCabecalhos(List<String> cabecalhos) {
        Map<String, Integer> mapa = new HashMap<>();
        for (int i = 0; i < cabecalhos.size(); i++) {
            String normalizado = normalizarTexto(cabecalhos.get(i));
            if (normalizado.contains("codigo") && normalizado.contains("barra")) {
                mapa.put(COL_CODIGO_BARRAS, i);
            } else if (normalizado.equals("sku")) {
                mapa.put(COL_SKU, i);
            } else if (normalizado.equals("produto") || normalizado.equals("descricao")) {
                mapa.put(COL_PRODUTO, i);
            } else if (normalizado.contains("quantidade")) {
                mapa.put(COL_QUANTIDADE, i);
            } else if (normalizado.equals("local")) {
                mapa.put(COL_LOCAL, i);
            }
        }
        return mapa;
    }

    public void validarColunasObrigatorias(Map<String, Integer> colunas) {
        if (!colunas.containsKey(COL_CODIGO_BARRAS)
                || !colunas.containsKey(COL_PRODUTO)
                || !colunas.containsKey(COL_QUANTIDADE)) {
            throw new PlanilhaInvalidaException(
                    "Colunas obrigatórias ausentes. Esperado: Código de barras, Produto e Quantidade."
            );
        }
    }

    public LinhaPlanilhaLida construirLinha(
            int numeroLinha,
            String codigo,
            String sku,
            String produto,
            String qtdTexto,
            String local,
            Set<String> chavesVistas
    ) {
        String erro = validarCamposLinha(codigo, produto, qtdTexto, local, chavesVistas);
        Integer quantidade = parseInteiroSeguro(qtdTexto);
        return new LinhaPlanilhaLida(numeroLinha, codigo, sku, produto, quantidade, local, erro);
    }

    private String validarCamposLinha(
            String codigo,
            String produto,
            String qtdTexto,
            String local,
            Set<String> chavesVistas
    ) {
        if (codigo.isEmpty()) return "Código de barras obrigatório.";
        if (produto.isEmpty()) return "Descrição do produto obrigatória.";

        Integer qtd = parseInteiroSeguro(qtdTexto);
        if (qtd == null || qtd < 0) return "Quantidade deve ser um número inteiro não negativo.";

        String chave = codigo + "::" + local.toUpperCase(Locale.ROOT);
        if (!chavesVistas.add(chave)) {
            return "Item duplicado na planilha para o mesmo local.";
        }
        return null;
    }

    private Integer parseInteiroSeguro(String valor) {
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String normalizarTexto(String texto) {
        String semBom = texto.replace("\uFEFF", "");
        String semAcento = Normalizer.normalize(semBom, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.trim().toLowerCase(Locale.ROOT);
    }
}

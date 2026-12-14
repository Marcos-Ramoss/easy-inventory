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

    public static final String COL_CODIGO = "codigo";
    public static final String COL_SKU = "sku";
    public static final String COL_NOME = "nome";
    public static final String COL_QUANTIDADE = "quantidade";
    public static final String COL_UNIDADE = "unidade";
    public static final String COL_ENDERECO = "endereco";

    public Map<String, Integer> mapearCabecalhos(List<String> cabecalhos) {
        Map<String, Integer> mapa = new HashMap<>();
        for (int i = 0; i < cabecalhos.size(); i++) {
            String normalizado = normalizarTexto(cabecalhos.get(i));
            if (normalizado.equals("codigo") || (normalizado.contains("codigo") && normalizado.contains("barra"))) {
                mapa.put(COL_CODIGO, i);
            } else if (normalizado.equals("sku")) {
                mapa.put(COL_SKU, i);
            } else if (normalizado.equals("nome") || normalizado.equals("produto") || normalizado.equals("descricao")) {
                mapa.put(COL_NOME, i);
            } else if (normalizado.contains("quantidade")) {
                mapa.put(COL_QUANTIDADE, i);
            } else if (normalizado.contains("unidade") || normalizado.equals("un")) {
                mapa.put(COL_UNIDADE, i);
            } else if (normalizado.equals("endereco") || normalizado.equals("local")) {
                mapa.put(COL_ENDERECO, i);
            }
        }
        return mapa;
    }

    public void validarColunasObrigatorias(Map<String, Integer> colunas) {
        if (!colunas.containsKey(COL_CODIGO)
                || !colunas.containsKey(COL_NOME)
                || !colunas.containsKey(COL_QUANTIDADE)) {
            throw new PlanilhaInvalidaException(
                    "Colunas obrigatórias ausentes. Esperado: Código (ou Código de barras), Nome (ou Produto) e Quantidade."
            );
        }
    }

    public LinhaPlanilhaLida construirLinha(
            int linha,
            String codigo,
            String sku,
            String nome,
            String qtdTexto,
            String unidade,
            String endereco,
            Set<String> chavesVistas
    ) {
        String erro = validarCamposLinha(codigo, nome, qtdTexto, endereco, chavesVistas);
        Integer quantidade = parseInteiroSeguro(qtdTexto);
        return new LinhaPlanilhaLida(linha, codigo, sku, nome, quantidade, unidade, endereco, erro);
    }

    private String validarCamposLinha(
            String codigo,
            String nome,
            String qtdTexto,
            String endereco,
            Set<String> chavesVistas
    ) {
        if (codigo.isEmpty()) return "Código obrigatório.";
        if (nome.isEmpty()) return "Nome do produto obrigatório.";

        Integer qtd = parseInteiroSeguro(qtdTexto);
        if (qtd == null || qtd < 0) return "Quantidade deve ser um número inteiro não negativo.";

        String chave = codigo + "::" + endereco.toUpperCase(Locale.ROOT);
        if (!chavesVistas.add(chave)) {
            return "Item duplicado na planilha para o mesmo endereço.";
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

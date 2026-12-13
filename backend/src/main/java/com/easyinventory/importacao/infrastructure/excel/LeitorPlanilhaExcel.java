package com.easyinventory.importacao.infrastructure.excel;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class LeitorPlanilhaExcel {

    private static final String COL_CODIGO_BARRAS = "codigo_barras";
    private static final String COL_SKU = "sku";
    private static final String COL_PRODUTO = "produto";
    private static final String COL_QUANTIDADE = "quantidade";
    private static final String COL_LOCAL = "local";

    public List<LinhaPlanilhaLida> ler(InputStream inputStream) {
        try (XSSFWorkbook workbook = new XSSFWorkbook(inputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new PlanilhaInvalidaException("A planilha não possui abas.");
            }
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) {
                throw new PlanilhaInvalidaException("Cabeçalho da planilha não encontrado.");
            }

            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            Map<String, Integer> colunas = mapearColunas(headerRow, formatter);
            validarColunasObrigatorias(colunas);

            return lerLinhasDados(sheet, headerRow.getRowNum(), colunas, formatter);
        } catch (IOException ex) {
            throw new PlanilhaInvalidaException("Não foi possível ler o arquivo Excel (.xlsx).");
        }
    }

    public String calcularSha256(byte[] conteudo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(conteudo));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algoritmo SHA-256 indisponível.", ex);
        }
    }

    private Map<String, Integer> mapearColunas(Row headerRow, DataFormatter formatter) {
        Map<String, Integer> mapa = new HashMap<>();
        for (Cell cell : headerRow) {
            String nomeNormalizado = normalizarTexto(formatter.formatCellValue(cell));
            if (nomeNormalizado.contains("codigo") && nomeNormalizado.contains("barra")) {
                mapa.put(COL_CODIGO_BARRAS, cell.getColumnIndex());
            } else if (nomeNormalizado.equals("sku")) {
                mapa.put(COL_SKU, cell.getColumnIndex());
            } else if (nomeNormalizado.equals("produto") || nomeNormalizado.equals("descricao")) {
                mapa.put(COL_PRODUTO, cell.getColumnIndex());
            } else if (nomeNormalizado.contains("quantidade")) {
                mapa.put(COL_QUANTIDADE, cell.getColumnIndex());
            } else if (nomeNormalizado.equals("local")) {
                mapa.put(COL_LOCAL, cell.getColumnIndex());
            }
        }
        return mapa;
    }

    private void validarColunasObrigatorias(Map<String, Integer> colunas) {
        if (!colunas.containsKey(COL_CODIGO_BARRAS)
                || !colunas.containsKey(COL_PRODUTO)
                || !colunas.containsKey(COL_QUANTIDADE)) {
            throw new PlanilhaInvalidaException(
                    "Colunas obrigatórias ausentes. Esperado: Código de barras, Produto e Quantidade."
            );
        }
    }

    private List<LinhaPlanilhaLida> lerLinhasDados(
            Sheet sheet,
            int headerIndex,
            Map<String, Integer> colunas,
            DataFormatter formatter
    ) {
        List<LinhaPlanilhaLida> linhas = new ArrayList<>();
        Set<String> chavesVistas = new HashSet<>();

        for (int i = headerIndex + 1; i <= sheet.getLastRowNum(); i++) {
            Row row = sheet.getRow(i);
            if (row == null || isLinhaVazia(row, formatter)) {
                continue;
            }
            linhas.add(processarLinha(row, i + 1, colunas, formatter, chavesVistas));
        }
        return linhas;
    }

    private LinhaPlanilhaLida processarLinha(
            Row row,
            int numeroLinha,
            Map<String, Integer> colunas,
            DataFormatter formatter,
            Set<String> chavesVistas
    ) {
        String codigo = lerTexto(row, colunas.get(COL_CODIGO_BARRAS), formatter);
        String sku = lerTexto(row, colunas.get(COL_SKU), formatter);
        String produto = lerTexto(row, colunas.get(COL_PRODUTO), formatter);
        String qtdTexto = lerTexto(row, colunas.get(COL_QUANTIDADE), formatter);
        String local = lerTexto(row, colunas.get(COL_LOCAL), formatter);

        String erro = validarCamposLinha(codigo, produto, qtdTexto, local, chavesVistas);
        Integer quantidade = erro == null ? Integer.parseInt(qtdTexto) : parseInteiroSeguro(qtdTexto);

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

    private String lerTexto(Row row, Integer colIndex, DataFormatter formatter) {
        if (colIndex == null) return "";
        Cell cell = row.getCell(colIndex);
        if (cell == null) return "";
        return formatter.formatCellValue(cell).trim();
    }

    private boolean isLinhaVazia(Row row, DataFormatter formatter) {
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    private Integer parseInteiroSeguro(String valor) {
        try {
            return Integer.valueOf(valor);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private String normalizarTexto(String texto) {
        String semAcento = Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return semAcento.trim().toLowerCase(Locale.ROOT);
    }
}

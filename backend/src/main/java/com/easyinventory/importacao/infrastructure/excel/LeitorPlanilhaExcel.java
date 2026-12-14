package com.easyinventory.importacao.infrastructure.excel;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaStrategy;
import com.easyinventory.importacao.infrastructure.leitor.ValidadorLinhaPlanilha;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.DataFormatter;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.ss.usermodel.WorkbookFactory;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Component
public class LeitorPlanilhaExcel implements LeitorPlanilhaStrategy {

    private static final List<String> EXTENSOES_SUPORTADAS = List.of(".xlsx", ".xls");

    private final ValidadorLinhaPlanilha validadorLinhaPlanilha;

    public LeitorPlanilhaExcel(ValidadorLinhaPlanilha validadorLinhaPlanilha) {
        this.validadorLinhaPlanilha = validadorLinhaPlanilha;
    }

    @Override
    public boolean suporta(String nomeArquivo) {
        if (nomeArquivo == null) return false;
        String lower = nomeArquivo.toLowerCase(Locale.ROOT);
        return EXTENSOES_SUPORTADAS.stream().anyMatch(lower::endsWith);
    }

    @Override
    public List<LinhaPlanilhaLida> ler(InputStream inputStream) {
        try (Workbook workbook = WorkbookFactory.create(inputStream)) {
            if (workbook.getNumberOfSheets() == 0) {
                throw new PlanilhaInvalidaException("A planilha não possui abas.");
            }
            Sheet sheet = workbook.getSheetAt(0);
            Row headerRow = sheet.getRow(sheet.getFirstRowNum());
            if (headerRow == null) {
                throw new PlanilhaInvalidaException("Cabeçalho da planilha não encontrado.");
            }

            DataFormatter formatter = new DataFormatter(Locale.ROOT);
            List<String> cabecalhos = lerCabecalhos(headerRow, formatter);
            Map<String, Integer> colunas = validadorLinhaPlanilha.mapearCabecalhos(cabecalhos);
            validadorLinhaPlanilha.validarColunasObrigatorias(colunas);

            return lerLinhasDados(sheet, headerRow.getRowNum(), colunas, formatter);
        } catch (IOException ex) {
            throw new PlanilhaInvalidaException("Não foi possível ler o arquivo Excel (.xlsx/.xls).");
        }
    }

    private List<String> lerCabecalhos(Row headerRow, DataFormatter formatter) {
        List<String> cabecalhos = new ArrayList<>();
        for (int i = 0; i < headerRow.getLastCellNum(); i++) {
            Cell cell = headerRow.getCell(i);
            cabecalhos.add(cell != null ? formatter.formatCellValue(cell) : "");
        }
        return cabecalhos;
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
            if (row == null || isLinhaVazia(row, formatter)) continue;

            linhas.add(validadorLinhaPlanilha.construirLinha(
                    i + 1,
                    lerTexto(row, colunas.get(ValidadorLinhaPlanilha.COL_CODIGO), formatter),
                    lerTexto(row, colunas.get(ValidadorLinhaPlanilha.COL_SKU), formatter),
                    lerTexto(row, colunas.get(ValidadorLinhaPlanilha.COL_NOME), formatter),
                    lerTexto(row, colunas.get(ValidadorLinhaPlanilha.COL_QUANTIDADE), formatter),
                    lerTexto(row, colunas.get(ValidadorLinhaPlanilha.COL_UNIDADE), formatter),
                    lerTexto(row, colunas.get(ValidadorLinhaPlanilha.COL_ENDERECO), formatter),
                    chavesVistas
            ));
        }
        return linhas;
    }

    private String lerTexto(Row row, Integer colIndex, DataFormatter formatter) {
        if (colIndex == null) return "";
        Cell cell = row.getCell(colIndex);
        return cell != null ? formatter.formatCellValue(cell).trim() : "";
    }

    private boolean isLinhaVazia(Row row, DataFormatter formatter) {
        for (Cell cell : row) {
            if (!formatter.formatCellValue(cell).trim().isEmpty()) {
                return false;
            }
        }
        return true;
    }
}

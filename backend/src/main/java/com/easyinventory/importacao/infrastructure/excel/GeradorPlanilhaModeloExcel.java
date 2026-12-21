package com.easyinventory.importacao.infrastructure.excel;

import org.apache.poi.ss.usermodel.BorderStyle;
import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Component
public class GeradorPlanilhaModeloExcel {

    private static final String[] COLUNAS = {
            "Código", "SKU", "Nome", "Quantidade", "Unidade", "Endereço"
    };

    public byte[] gerar() {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Modelo Importação");
            CellStyle headerStyle = criarEstiloCabecalho(workbook);
            CellStyle bodyStyle = criarEstiloCorpo(workbook);

            Row header = sheet.createRow(0);
            header.setHeightInPoints(24);
            for (int i = 0; i < COLUNAS.length; i++) {
                Cell cell = header.createCell(i);
                cell.setCellValue(COLUNAS[i]);
                cell.setCellStyle(headerStyle);
            }

            adicionarLinhaExemplo(sheet, 1, bodyStyle, "00789000001", "SKU-001", "Camiseta Básica Branca", 15, "UN", "A-01");
            adicionarLinhaExemplo(sheet, 2, bodyStyle, "00789000002", "SKU-002", "Calça Jeans Azul", 20, "UN", "A-02");

            for (int i = 0; i < COLUNAS.length; i++) {
                sheet.autoSizeColumn(i);
                sheet.setColumnWidth(i, sheet.getColumnWidth(i) + 1024);
            }

            workbook.write(out);
            return out.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("Erro ao gerar planilha modelo.", ex);
        }
    }

    private void adicionarLinhaExemplo(
            Sheet sheet,
            int idx,
            CellStyle style,
            String codigo,
            String sku,
            String nome,
            int quantidade,
            String unidade,
            String endereco
    ) {
        Row row = sheet.createRow(idx);
        row.setHeightInPoints(20);
        criarCelulaTexto(row, 0, codigo, style);
        criarCelulaTexto(row, 1, sku, style);
        criarCelulaTexto(row, 2, nome, style);
        Cell qtdCell = row.createCell(3);
        qtdCell.setCellValue(quantidade);
        qtdCell.setCellStyle(style);
        criarCelulaTexto(row, 4, unidade, style);
        criarCelulaTexto(row, 5, endereco, style);
    }

    private void criarCelulaTexto(Row row, int col, String valor, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(valor);
        cell.setCellStyle(style);
    }

    private CellStyle criarEstiloCabecalho(XSSFWorkbook wb) {
        Font font = wb.createFont();
        font.setBold(true);
        font.setColor(IndexedColors.WHITE.getIndex());

        XSSFCellStyle style = wb.createCellStyle();
        style.setFillForegroundColor(new XSSFColor(new Color(30, 58, 138), null));
        style.setFillPattern(FillPatternType.SOLID_FOREGROUND);
        style.setFont(font);
        aplicarBordaFina(style);
        return style;
    }

    private CellStyle criarEstiloCorpo(XSSFWorkbook wb) {
        XSSFCellStyle style = wb.createCellStyle();
        aplicarBordaFina(style);
        return style;
    }

    private void aplicarBordaFina(CellStyle style) {
        style.setBorderTop(BorderStyle.THIN);
        style.setBorderBottom(BorderStyle.THIN);
        style.setBorderLeft(BorderStyle.THIN);
        style.setBorderRight(BorderStyle.THIN);
        style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
    }
}

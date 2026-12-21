package com.easyinventory.importacao.infrastructure.excel;

import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeradorPlanilhaModeloExcelTest {

    private final GeradorPlanilhaModeloExcel gerador = new GeradorPlanilhaModeloExcel();

    @Test
    void deveGerarPlanilhaModeloComCabecalhoEsperadoEExemplos() throws Exception {
        byte[] bytes = gerador.gerar();

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(1, wb.getNumberOfSheets());
            Row header = wb.getSheetAt(0).getRow(0);
            assertEquals("Código", header.getCell(0).getStringCellValue());
            assertEquals("SKU", header.getCell(1).getStringCellValue());
            assertEquals("Nome", header.getCell(2).getStringCellValue());
            assertEquals("Quantidade", header.getCell(3).getStringCellValue());
            assertEquals("Unidade", header.getCell(4).getStringCellValue());
            assertEquals("Endereço", header.getCell(5).getStringCellValue());
        }
    }
}

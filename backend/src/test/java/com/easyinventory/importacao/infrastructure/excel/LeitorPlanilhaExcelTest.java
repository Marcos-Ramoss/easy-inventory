package com.easyinventory.importacao.infrastructure.excel;

import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.leitor.ValidadorLinhaPlanilha;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitorPlanilhaExcelTest {

    private final LeitorPlanilhaExcel leitor = new LeitorPlanilhaExcel(new ValidadorLinhaPlanilha());

    @Test
    void deveLerPlanilhaPreservandoZerosAEsquerdaEDetectandoDuplicidade() throws Exception {
        byte[] xlsx = gerarPlanilhaTeste();

        List<LinhaPlanilhaLida> linhas = leitor.ler(new ByteArrayInputStream(xlsx));

        assertEquals(2, linhas.size());
        assertTrue(linhas.get(0).isValida());
        assertEquals("007890001", linhas.get(0).getCodigoBarras());
        assertEquals(15, linhas.get(0).getQuantidadeEsperada());
        assertFalse(linhas.get(1).isValida());
        assertEquals("Item duplicado na planilha para o mesmo local.", linhas.get(1).getErro());
    }

    private byte[] gerarPlanilhaTeste() throws Exception {
        try (XSSFWorkbook workbook = new XSSFWorkbook(); ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Sheet sheet = workbook.createSheet("Estoque");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("Código de barras");
            header.createCell(1).setCellValue("SKU");
            header.createCell(2).setCellValue("Produto");
            header.createCell(3).setCellValue("Quantidade esperada");
            header.createCell(4).setCellValue("Local");

            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("007890001");
            r1.createCell(1).setCellValue("CAM-001");
            r1.createCell(2).setCellValue("Camiseta");
            r1.createCell(3).setCellValue(15);
            r1.createCell(4).setCellValue("A-01");

            Row r2 = sheet.createRow(2);
            r2.createCell(0).setCellValue("007890001");
            r2.createCell(1).setCellValue("CAM-001");
            r2.createCell(2).setCellValue("Camiseta");
            r2.createCell(3).setCellValue(5);
            r2.createCell(4).setCellValue("A-01");

            workbook.write(out);
            return out.toByteArray();
        }
    }
}

package com.easyinventory.relatorio.infrastructure.excel;

import com.easyinventory.inventario.api.dto.DivergenciaItemResponse;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GeradorRelatorioExcelTest {

    private final GeradorRelatorioExcel gerador = new GeradorRelatorioExcel();

    @Test
    void deveGerarXlsxComTresAbasEsperadas() throws Exception {
        Inventario inv = new Inventario(
                UUID.randomUUID(), UUID.randomUUID(), UUID.randomUUID(),
                "INV-0001", LocalDate.now(), StatusInventario.ENCERRADO,
                UUID.randomUUID(), OffsetDateTime.now()
        );
        List<DivergenciaItemResponse> itens = List.of(
                new DivergenciaItemResponse(
                        UUID.randomUUID(), "Camiseta", 15, 10, 10, null, 10, -5, (short) 2, (short) 2, "VALIDADO"
                )
        );

        byte[] bytes = gerador.gerar(inv, itens);

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(3, wb.getNumberOfSheets());
            assertEquals("Resumo", wb.getSheetName(0));
            assertEquals("Resultado", wb.getSheetName(1));
            assertEquals("Histórico de Contagens", wb.getSheetName(2));
        }
    }
}

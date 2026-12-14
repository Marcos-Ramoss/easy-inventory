package com.easyinventory.relatorio.infrastructure.excel;

import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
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
                "INV-0001", LocalDate.now(), StatusInventario.FINALIZADO, OffsetDateTime.now()
        );
        ItemInventario item = new ItemInventario(
                UUID.randomUUID(), inv.getId(), "789001", "SKU-1", "Camiseta",
                15, "UN", "A-01", 2, StatusInventarioItem.EM_CONTAGEM
        );
        item.validarNaRodada(10, (short) 2);
        List<DivergenciaItemResult> itens = List.of(
                new DivergenciaItemResult(item, 10, "Marcos", 10, "Claudemir", null, null, -5)
        );

        byte[] bytes = gerador.gerar(inv, itens);

        try (XSSFWorkbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertEquals(3, wb.getNumberOfSheets());
            assertEquals("Resumo", wb.getSheetName(0));
            assertEquals("Resultado", wb.getSheetName(1));
            assertEquals("Histórico de Rodadas", wb.getSheetName(2));
        }
    }
}

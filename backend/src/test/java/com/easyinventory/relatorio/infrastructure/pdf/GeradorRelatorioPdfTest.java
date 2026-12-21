package com.easyinventory.relatorio.infrastructure.pdf;

import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GeradorRelatorioPdfTest {

    private final GeradorRelatorioPdf gerador = new GeradorRelatorioPdf();

    @Test
    void deveGerarPdfValidoComCabecalhoCustomizadoEAssinaturas() {
        Cliente cliente = new Cliente(UUID.randomUUID(), "Supermercado Modelo", "11222333000181", "ATIVO", OffsetDateTime.now());
        Inventario inv = new Inventario(
                UUID.randomUUID(), cliente.getId(), UUID.randomUUID(),
                "Inventário 21/12/2026", LocalDate.now(), StatusInventario.FINALIZADO, OffsetDateTime.now()
        );
        ItemInventario item = new ItemInventario(
                UUID.randomUUID(), inv.getId(), "001", "SKU-1", "Camiseta",
                15, "UN", "A-01", 2, StatusInventarioItem.EM_CONTAGEM
        );
        item.validarNaRodada(14, (short) 2);
        List<DivergenciaItemResult> itens = List.of(
                new DivergenciaItemResult(item, 14, "Marcos", 14, "Claudemir", null, null, -1)
        );

        ConfiguracaoPdfCliente config = ConfiguracaoPdfCliente.padrao(cliente.getId());
        config.atualizar("#0F766E", "Fechamento Mensal", "Loja Centro", "Documento oficial", "Gerente", "Auditor", true, null, UUID.randomUUID());

        byte[] pdf = gerador.gerar(inv, cliente, itens, config);

        assertTrue(pdf.length > 500);
        assertEquals("%PDF", new String(pdf, 0, 4));
    }
}

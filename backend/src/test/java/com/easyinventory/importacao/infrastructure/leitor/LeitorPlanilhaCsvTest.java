package com.easyinventory.importacao.infrastructure.leitor;

import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitorPlanilhaCsvTest {

    private final LeitorPlanilhaCsv leitor = new LeitorPlanilhaCsv(new ValidadorLinhaPlanilha());

    @Test
    void deveLerCsvComPontoEVirgulaPreservandoZerosEDetectandoErros() {
        String csv = """
                \uFEFFCódigo de barras;SKU;Produto;Quantidade esperada;Local
                00789000001;CAM-001;Camiseta;15;A-01
                ;CAL-002;Calça Jeans;20;A-02
                00789000001;CAM-001;Camiseta;5;A-01
                """;

        List<LinhaPlanilhaLida> linhas = leitor.ler(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        assertEquals(3, linhas.size());
        assertTrue(linhas.get(0).isValida());
        assertEquals("00789000001", linhas.get(0).getCodigoBarras());
        assertEquals(15, linhas.get(0).getQuantidadeEsperada());
        assertFalse(linhas.get(1).isValida());
        assertFalse(linhas.get(2).isValida());
    }
}

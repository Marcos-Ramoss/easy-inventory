package com.easyinventory.importacao.application.validator;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorImportacaoTest {

    private final ValidatorImportacao validator = new ValidatorImportacao();

    @Test
    void deveRejeitarArquivoComExtensaoInvalida() {
        MockMultipartFile csv = new MockMultipartFile("arquivo", "dados.csv", "text/csv", "a,b".getBytes());
        assertThrows(PlanilhaInvalidaException.class, () -> validator.validarArquivo(csv));
    }

    @Test
    void deveAceitarArquivoXlsxNaoVazio() {
        MockMultipartFile xlsx = new MockMultipartFile(
                "arquivo",
                "estoque.xlsx",
                "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                new byte[]{1, 2, 3}
        );
        assertDoesNotThrow(() -> validator.validarArquivo(xlsx));
    }

    @Test
    void deveRejeitarConfirmacaoQuandoHouverLinhaComErro() {
        List<LinhaPlanilhaLida> linhas = List.of(
                new LinhaPlanilhaLida(2, "7891", "SKU-1", "Produto A", 10, "A-01", null),
                new LinhaPlanilhaLida(3, "", "SKU-2", "Produto B", 5, "A-02", "Código de barras obrigatório.")
        );
        assertThrows(PlanilhaInvalidaException.class, () -> validator.validarLinhasParaConfirmacao(linhas));
    }
}

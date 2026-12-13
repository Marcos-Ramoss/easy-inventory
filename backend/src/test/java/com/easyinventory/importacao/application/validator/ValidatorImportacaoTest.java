package com.easyinventory.importacao.application.validator;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.excel.LeitorPlanilhaExcel;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaCsv;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import com.easyinventory.importacao.infrastructure.leitor.ValidadorLinhaPlanilha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ValidatorImportacaoTest {

    private ValidatorImportacao validator;

    @BeforeEach
    void setUp() {
        ValidadorLinhaPlanilha validadorLinha = new ValidadorLinhaPlanilha();
        LeitorPlanilhaResolver resolver = new LeitorPlanilhaResolver(List.of(
                new LeitorPlanilhaExcel(validadorLinha),
                new LeitorPlanilhaCsv(validadorLinha)
        ));
        validator = new ValidatorImportacao(resolver);
    }

    @Test
    void deveRejeitarArquivoComExtensaoNaoSuportada() {
        MockMultipartFile pdf = new MockMultipartFile("arquivo", "dados.pdf", "application/pdf", "a,b".getBytes());
        assertThrows(PlanilhaInvalidaException.class, () -> validator.validarArquivo(pdf));
    }

    @Test
    void deveAceitarXlsxXlsECsv() {
        MockMultipartFile xlsx = new MockMultipartFile("arquivo", "estoque.xlsx", "application/octet-stream", new byte[]{1});
        MockMultipartFile xls = new MockMultipartFile("arquivo", "estoque.xls", "application/octet-stream", new byte[]{1});
        MockMultipartFile csv = new MockMultipartFile("arquivo", "estoque.csv", "text/csv", "a;b".getBytes());
        assertDoesNotThrow(() -> validator.validarArquivo(xlsx));
        assertDoesNotThrow(() -> validator.validarArquivo(xls));
        assertDoesNotThrow(() -> validator.validarArquivo(csv));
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

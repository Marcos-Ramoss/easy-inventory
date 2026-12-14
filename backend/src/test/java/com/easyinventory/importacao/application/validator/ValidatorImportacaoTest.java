package com.easyinventory.importacao.application.validator;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.excel.LeitorPlanilhaExcel;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaCsv;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import com.easyinventory.importacao.infrastructure.leitor.ValidadorLinhaPlanilha;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
        assertThrows(PlanilhaInvalidaException.class,
                () -> validator.validarArquivo("dados.pdf", "a,b".getBytes()));
    }

    @Test
    void deveAceitarXlsxXlsECsv() {
        assertDoesNotThrow(() -> validator.validarArquivo("estoque.xlsx", new byte[]{1}));
        assertDoesNotThrow(() -> validator.validarArquivo("estoque.xls", new byte[]{1}));
        assertDoesNotThrow(() -> validator.validarArquivo("estoque.csv", "a;b".getBytes()));
    }

    @Test
    void deveRejeitarConfirmacaoQuandoHouverLinhaComErro() {
        List<LinhaPlanilhaLida> linhas = List.of(
                new LinhaPlanilhaLida(2, "7891", "SKU-1", "Produto A", 10, "UN", "A-01", null),
                new LinhaPlanilhaLida(3, "", "SKU-2", "Produto B", 5, "UN", "A-02", "Código obrigatório.")
        );
        assertThrows(PlanilhaInvalidaException.class, () -> validator.validarLinhasParaConfirmacao(linhas));
    }
}

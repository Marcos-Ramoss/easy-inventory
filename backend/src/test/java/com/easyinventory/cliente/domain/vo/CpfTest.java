package com.easyinventory.cliente.domain.vo;

import com.easyinventory.cliente.domain.exception.CpfInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CpfTest {

    @Test
    void deveAceitarCpfValidoFormatadoENormalizarPara11Digitos() {
        String normalizado = Cpf.normalizarOuNulo("529.982.247-25");
        assertEquals("52998224725", normalizado);
    }

    @Test
    void deveRetornarNuloQuandoCpfForNuloOuVazio() {
        assertNull(Cpf.normalizarOuNulo(null));
        assertNull(Cpf.normalizarOuNulo("   "));
    }

    @Test
    void deveRejeitarCpfComDigitosRepetidosOuTamanhoInvalido() {
        assertThrows(CpfInvalidoException.class, () -> Cpf.normalizarOuNulo("11111111111"));
        assertThrows(CpfInvalidoException.class, () -> Cpf.normalizarOuNulo("123456"));
        assertThrows(CpfInvalidoException.class, () -> Cpf.normalizarOuNulo("52998224720"));
    }
}

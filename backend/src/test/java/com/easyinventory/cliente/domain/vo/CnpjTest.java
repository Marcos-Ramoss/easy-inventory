package com.easyinventory.cliente.domain.vo;

import com.easyinventory.cliente.domain.exception.CnpjInvalidoException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CnpjTest {

    @Test
    void deveAceitarCnpjValidoFormatadoENormalizarPara14Digitos() {
        String normalizado = Cnpj.normalizarOuNulo("11.222.333/0001-81");
        assertEquals("11222333000181", normalizado);
    }

    @Test
    void deveRetornarNuloQuandoCnpjForNuloOuVazio() {
        assertNull(Cnpj.normalizarOuNulo(null));
        assertNull(Cnpj.normalizarOuNulo("  "));
    }

    @Test
    void deveRejeitarCnpjComDigitosRepetidosOuTamanhoInvalido() {
        assertThrows(CnpjInvalidoException.class, () -> Cnpj.normalizarOuNulo("00000000000000"));
        assertThrows(CnpjInvalidoException.class, () -> Cnpj.normalizarOuNulo("11222333"));
        assertThrows(CnpjInvalidoException.class, () -> Cnpj.normalizarOuNulo("11222333000180"));
    }
}

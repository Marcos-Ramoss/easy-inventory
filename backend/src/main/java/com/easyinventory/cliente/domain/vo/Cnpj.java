package com.easyinventory.cliente.domain.vo;

import com.easyinventory.cliente.domain.exception.CnpjInvalidoException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class Cnpj {

    private static final int TAMANHO_CNPJ = 14;
    private static final int[] PESOS_PRIMEIRO_DIGITO = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO_DIGITO = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private final String valor;

    private Cnpj(String valor) {
        this.valor = valor;
    }

    public static Cnpj ofNullable(String cnpjBruto) {
        if (cnpjBruto == null || cnpjBruto.isBlank()) {
            return null;
        }
        String digitos = cnpjBruto.replaceAll("\\D", "");
        if (!ehValido(digitos)) {
            throw new CnpjInvalidoException("CNPJ inválido. Informe 14 dígitos válidos.");
        }
        return new Cnpj(digitos);
    }

    public static String normalizarOuNulo(String cnpjBruto) {
        Cnpj cnpj = ofNullable(cnpjBruto);
        return cnpj != null ? cnpj.getValor() : null;
    }

    private static boolean ehValido(String digitos) {
        if (digitos.length() != TAMANHO_CNPJ || digitos.chars().distinct().count() == 1) {
            return false;
        }
        int primeiroDigito = calcularDigito(digitos, PESOS_PRIMEIRO_DIGITO);
        int segundoDigito = calcularDigito(digitos, PESOS_SEGUNDO_DIGITO);
        return Character.getNumericValue(digitos.charAt(12)) == primeiroDigito
                && Character.getNumericValue(digitos.charAt(13)) == segundoDigito;
    }

    private static int calcularDigito(String digitos, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += Character.getNumericValue(digitos.charAt(i)) * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}

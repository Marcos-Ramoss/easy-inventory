package com.easyinventory.cliente.domain.vo;

import com.easyinventory.cliente.domain.exception.CpfInvalidoException;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode
public class Cpf {

    private static final int TAMANHO_CPF = 11;
    private final String valor;

    private Cpf(String valor) {
        this.valor = valor;
    }

    public static Cpf ofNullable(String cpfBruto) {
        if (cpfBruto == null || cpfBruto.isBlank()) {
            return null;
        }
        String digitos = cpfBruto.replaceAll("\\D", "");
        if (!ehValido(digitos)) {
            throw new CpfInvalidoException("CPF inválido. Informe 11 dígitos válidos.");
        }
        return new Cpf(digitos);
    }

    public static String normalizarOuNulo(String cpfBruto) {
        Cpf cpf = ofNullable(cpfBruto);
        return cpf != null ? cpf.getValor() : null;
    }

    private static boolean ehValido(String digitos) {
        if (digitos.length() != TAMANHO_CPF || digitos.chars().distinct().count() == 1) {
            return false;
        }
        int primeiroDigito = calcularDigito(digitos, 9, 10);
        int segundoDigito = calcularDigito(digitos, 10, 11);
        return Character.getNumericValue(digitos.charAt(9)) == primeiroDigito
                && Character.getNumericValue(digitos.charAt(10)) == segundoDigito;
    }

    private static int calcularDigito(String digitos, int limite, int pesoInicial) {
        int soma = 0;
        for (int i = 0; i < limite; i++) {
            soma += Character.getNumericValue(digitos.charAt(i)) * (pesoInicial - i);
        }
        int resto = (soma * 10) % 11;
        return resto == 10 ? 0 : resto;
    }
}

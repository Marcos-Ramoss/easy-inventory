package com.easyinventory.common.application.result;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.List;

@Getter
@AllArgsConstructor
public class PaginaResult<T> {

    private final List<T> itens;
    private final long totalElementos;
    private final int page;
    private final int size;
    private final int totalPaginas;

    public static <T> PaginaResult<T> paginar(List<T> filtrados, int page, int size) {
        int paginaSegura = Math.max(0, page);
        int tamanhoSeguro = Math.min(Math.max(1, size), 100);
        int total = filtrados.size();
        int totalPaginas = total == 0 ? 0 : (int) Math.ceil((double) total / tamanhoSeguro);
        int inicio = Math.min(paginaSegura * tamanhoSeguro, total);
        int fim = Math.min(inicio + tamanhoSeguro, total);
        return new PaginaResult<>(filtrados.subList(inicio, fim), total, paginaSegura, tamanhoSeguro, totalPaginas);
    }
}

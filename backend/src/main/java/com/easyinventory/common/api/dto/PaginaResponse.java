package com.easyinventory.common.api.dto;

import com.easyinventory.common.application.result.PaginaResult;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
import java.util.function.Function;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class PaginaResponse<T> {

    private List<T> itens;
    private long totalElementos;
    private int page;
    private int size;
    private int totalPaginas;

    public static <S, T> PaginaResponse<T> from(PaginaResult<S> result, Function<S, T> mapper) {
        List<T> mapped = result.getItens().stream().map(mapper).toList();
        return new PaginaResponse<>(
                mapped,
                result.getTotalElementos(),
                result.getPage(),
                result.getSize(),
                result.getTotalPaginas()
        );
    }
}

package com.easyinventory.inventario.application.mapper;

import com.easyinventory.inventario.api.dto.InventarioDetalheResponse;
import com.easyinventory.inventario.api.dto.InventarioItemResponse;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class InventarioMapper {

    public InventarioResponse toResponse(Inventario inventario, long totalItens) {
        return new InventarioResponse(
                inventario.getId(),
                inventario.getEmpresaId(),
                inventario.getEstoqueId(),
                inventario.getDescricao(),
                inventario.getDataReferencia(),
                inventario.getStatus().name(),
                totalItens,
                inventario.getCriadoEm(),
                inventario.getPublicadoEm()
        );
    }

    public InventarioItemResponse toItemResponse(InventarioItem item) {
        return new InventarioItemResponse(
                item.getId(),
                item.getProdutoId(),
                item.getLocalId(),
                item.getDescricaoSnapshot(),
                item.getQuantidadeOriginal(),
                item.getQuantidadeValidada(),
                item.getEtapaAtual(),
                item.getEtapaValidacao(),
                item.getStatus().name()
        );
    }

    public InventarioDetalheResponse toDetalheResponse(Inventario inventario, List<InventarioItem> itens) {
        List<InventarioItemResponse> itensResponse = itens.stream()
                .map(this::toItemResponse)
                .toList();
        return new InventarioDetalheResponse(toResponse(inventario, itens.size()), itensResponse);
    }
}

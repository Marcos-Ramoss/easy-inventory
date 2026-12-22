package com.easyinventory.inventario.application.mapper;

import com.easyinventory.inventario.api.dto.CriarInventarioRequest;
import com.easyinventory.inventario.api.dto.DivergenciaItemResponse;
import com.easyinventory.inventario.api.dto.DivergenciasPaginadasResponse;
import com.easyinventory.inventario.api.dto.HistoricoMovimentoItemResponse;
import com.easyinventory.inventario.api.dto.InventarioDetalheResponse;
import com.easyinventory.inventario.api.dto.InventarioItemResponse;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.api.dto.ResolverExcecaoRequest;
import com.easyinventory.inventario.application.command.CriarInventarioCommand;
import com.easyinventory.inventario.application.command.ResolverExcecaoCommand;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.application.result.DivergenciasPaginadasResult;
import com.easyinventory.inventario.application.result.HistoricoMovimentoItemResult;
import com.easyinventory.inventario.application.result.InventarioComTotalResult;
import com.easyinventory.inventario.application.result.InventarioDetalheResult;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import org.springframework.stereotype.Component;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Component
public class InventarioMapper {

    private static final DateTimeFormatter DATA_BR = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    public CriarInventarioCommand toCommand(CriarInventarioRequest request, UUID usuarioId) {
        String descricao = (request.getDescricao() != null && !request.getDescricao().isBlank())
                ? request.getDescricao().trim()
                : "Inventário " + request.getData().format(DATA_BR);
        return new CriarInventarioCommand(
                request.getClienteId(),
                descricao,
                request.getData(),
                usuarioId
        );
    }

    public ResolverExcecaoCommand toCommand(
            UUID inventarioId,
            UUID itemId,
            ResolverExcecaoRequest request,
            UUID supervisorId
    ) {
        return new ResolverExcecaoCommand(
                inventarioId,
                itemId,
                request.getQuantidadeValidada(),
                request.getJustificativa().trim(),
                supervisorId
        );
    }

    public InventarioResponse toResponse(InventarioComTotalResult result) {
        return toResponse(result.getInventario(), result.getTotalItens());
    }

    public InventarioResponse toResponse(Inventario inventario, long totalItens) {
        return new InventarioResponse(
                inventario.getId(),
                inventario.getClienteId(),
                inventario.getDescricao(),
                inventario.getData(),
                inventario.getStatus().name(),
                totalItens,
                inventario.getCriadoEm(),
                inventario.getLiberadoEm(),
                inventario.getFinalizadoEm()
        );
    }

    public InventarioItemResponse toItemResponse(ItemInventario item) {
        return new InventarioItemResponse(
                item.getId(),
                item.getCodigo(),
                item.getSku(),
                item.getNome(),
                item.getQuantidadeSistema(),
                item.getUnidadeMedida(),
                item.getEndereco(),
                item.getLinha(),
                item.getQuantidadeValidada(),
                item.getRodadaValidacao(),
                item.getStatus().name()
        );
    }

    public InventarioDetalheResponse toDetalheResponse(InventarioDetalheResult result) {
        List<InventarioItemResponse> itensResponse = result.getItens().stream()
                .map(this::toItemResponse)
                .toList();
        return new InventarioDetalheResponse(
                toResponse(result.getInventario(), result.getItens().size()),
                itensResponse
        );
    }

    public DivergenciaItemResponse toDivergenciaResponse(DivergenciaItemResult result) {
        ItemInventario item = result.getItem();
        return new DivergenciaItemResponse(
                item.getId(),
                item.getCodigo(),
                item.getNome(),
                item.getUnidadeMedida(),
                item.getEndereco(),
                item.getQuantidadeSistema(),
                result.getRodada1(),
                result.getOperador1(),
                result.getRodada2(),
                result.getOperador2(),
                result.getRodada3(),
                result.getOperador3(),
                item.getQuantidadeValidada(),
                result.getDiferenca(),
                item.getRodadaValidacao(),
                item.getStatus().name()
        );
    }

    public DivergenciasPaginadasResponse toDivergenciasPaginadasResponse(DivergenciasPaginadasResult result) {
        List<DivergenciaItemResponse> itens = result.getItens().stream()
                .map(this::toDivergenciaResponse)
                .toList();
        return new DivergenciasPaginadasResponse(
                itens,
                result.getTotalElementos(),
                result.getTotalProdutos(),
                result.getTotalSemDivergencia(),
                result.getTotalComDivergencia(),
                result.getOperadores(),
                result.getPage(),
                result.getSize(),
                result.getTotalPaginas()
        );
    }

    public HistoricoMovimentoItemResponse toHistoricoResponse(HistoricoMovimentoItemResult result) {
        return new HistoricoMovimentoItemResponse(
                result.getId(),
                result.getNumeroContagem(),
                result.getOperadorNome(),
                result.getTipoMovimento(),
                result.getQuantidadeAnterior(),
                result.getQuantidadeInformada(),
                result.getQuantidadeNova(),
                result.getOrigem(),
                result.getCriadoEm()
        );
    }
}

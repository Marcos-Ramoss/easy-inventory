package com.easyinventory.relatorio.application.mapper;

import com.easyinventory.relatorio.api.dto.DashboardResumoResponse;
import com.easyinventory.relatorio.api.dto.ItemDashboardResumoDto;
import com.easyinventory.relatorio.application.result.DashboardResumoResult;
import com.easyinventory.relatorio.application.result.ItemDashboardResumoResult;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class RelatorioMapper {

    public DashboardResumoResponse toResponse(DashboardResumoResult result) {
        List<ItemDashboardResumoDto> recentes = result.getItensRecentes().stream()
                .map(this::toItemDto)
                .toList();

        return new DashboardResumoResponse(
                result.getClienteId(),
                result.getInventariosAtivos(),
                result.getInventariosFinalizados(),
                result.getTotalItensPrevistos(),
                result.getItensValidados(),
                result.getItensPendentes(),
                result.getTotalFaltas(),
                result.getTotalSobras(),
                result.getProgressoPercentual(),
                result.getAcuracidadePercentual(),
                recentes
        );
    }

    public ItemDashboardResumoDto toItemDto(ItemDashboardResumoResult item) {
        return new ItemDashboardResumoDto(
                item.getInventarioId(),
                item.getInventarioDescricao(),
                item.getNome(),
                item.getEndereco(),
                item.getStatus()
        );
    }
}

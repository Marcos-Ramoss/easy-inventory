package com.easyinventory.relatorio.application.mapper;

import com.easyinventory.relatorio.api.dto.ConfiguracaoPdfResponse;
import com.easyinventory.relatorio.api.dto.DashboardResumoResponse;
import com.easyinventory.relatorio.api.dto.ItemDashboardResumoDto;
import com.easyinventory.relatorio.api.dto.SalvarConfiguracaoPdfRequest;
import com.easyinventory.relatorio.application.command.SalvarConfiguracaoPdfCommand;
import com.easyinventory.relatorio.application.result.DashboardResumoResult;
import com.easyinventory.relatorio.application.result.ItemDashboardResumoResult;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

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

    public SalvarConfiguracaoPdfCommand toCommand(UUID clienteId, SalvarConfiguracaoPdfRequest req, UUID usuarioId) {
        return new SalvarConfiguracaoPdfCommand(
                clienteId,
                req.getCorPrimaria(),
                req.getTituloRelatorio(),
                req.getSubtituloRelatorio(),
                req.getTextoRodape(),
                req.getAssinatura1Label(),
                req.getAssinatura2Label(),
                req.isExibirDivergencias(),
                req.getLogoBase64(),
                usuarioId
        );
    }

    public ConfiguracaoPdfResponse toResponse(ConfiguracaoPdfCliente config) {
        return new ConfiguracaoPdfResponse(
                config.getClienteId(),
                config.getCorPrimaria(),
                config.getTituloRelatorio(),
                config.getSubtituloRelatorio(),
                config.getTextoRodape(),
                config.getAssinatura1Label(),
                config.getAssinatura2Label(),
                config.isExibirDivergencias(),
                config.getLogoBase64()
        );
    }
}

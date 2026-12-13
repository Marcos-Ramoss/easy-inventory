package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.relatorio.api.dto.DashboardResumoResponse;
import com.easyinventory.relatorio.api.dto.ItemDashboardResumoDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ObterDashboardResumoUseCase {

    private static final int LIMITE_ITENS_RECENTES = 15;

    private final ValidatorEmpresa validatorEmpresa;
    private final InventarioRepository inventarioRepository;
    private final InventarioItemRepository inventarioItemRepository;

    public ObterDashboardResumoUseCase(
            ValidatorEmpresa validatorEmpresa,
            InventarioRepository inventarioRepository,
            InventarioItemRepository inventarioItemRepository
    ) {
        this.validatorEmpresa = validatorEmpresa;
        this.inventarioRepository = inventarioRepository;
        this.inventarioItemRepository = inventarioItemRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResumoResponse executar(UUID empresaId, UUID usuarioId) {
        validatorEmpresa.validarAcessoEmpresa(empresaId, usuarioId);
        List<Inventario> inventarios = inventarioRepository.findByEmpresaIdOrderByCriadoEmDesc(empresaId);

        int ativos = 0;
        int encerrados = 0;
        int totalItens = 0;
        int validados = 0;
        int faltas = 0;
        int sobras = 0;
        int semDivergencia = 0;
        List<ItemDashboardResumoDto> recentes = new ArrayList<>();

        for (Inventario inv : inventarios) {
            if (inv.getStatus() == StatusInventario.ENCERRADO) encerrados++;
            else if (inv.getStatus() != StatusInventario.CANCELADO) ativos++;

            for (InventarioItem item : inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inv.getId())) {
                totalItens++;
                if (item.getStatus() == StatusInventarioItem.VALIDADO && item.getQuantidadeValidada() != null) {
                    validados++;
                    int diff = item.getQuantidadeValidada() - item.getQuantidadeOriginal();
                    if (diff < 0) faltas += Math.abs(diff);
                    else if (diff > 0) sobras += diff;
                    else semDivergencia++;
                }
                if (recentes.size() < LIMITE_ITENS_RECENTES) {
                    recentes.add(new ItemDashboardResumoDto(
                            inv.getId(), inv.getDescricao(), item.getDescricaoSnapshot(),
                            item.getEtapaAtual(), item.getStatus().name()
                    ));
                }
            }
        }

        int pendentes = totalItens - validados;
        int progresso = totalItens > 0 ? Math.round((validados * 100f) / totalItens) : 0;
        int acuracidade = validados > 0 ? Math.round((semDivergencia * 100f) / validados) : 0;

        return new DashboardResumoResponse(
                empresaId, ativos, encerrados, totalItens, validados, pendentes,
                faltas, sobras, progresso, acuracidade, recentes
        );
    }
}

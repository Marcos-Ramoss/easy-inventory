package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import com.easyinventory.relatorio.application.result.DashboardResumoResult;
import com.easyinventory.relatorio.application.result.ItemDashboardResumoResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class ObterDashboardResumoUseCase {

    private static final int LIMITE_ITENS_RECENTES = 15;

    private final ValidatorCliente validatorCliente;
    private final InventarioRepository inventarioRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public ObterDashboardResumoUseCase(
            ValidatorCliente validatorCliente,
            InventarioRepository inventarioRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorCliente = validatorCliente;
        this.inventarioRepository = inventarioRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional(readOnly = true)
    public DashboardResumoResult executar(UUID clienteId, UUID usuarioId) {
        validatorCliente.validarAcessoCliente(clienteId, usuarioId);
        List<Inventario> inventarios = inventarioRepository.findByClienteIdOrderByCriadoEmDesc(clienteId);

        int ativos = 0;
        int finalizados = 0;
        int totalItens = 0;
        int validados = 0;
        int faltas = 0;
        int sobras = 0;
        int semDivergencia = 0;
        List<ItemDashboardResumoResult> recentes = new ArrayList<>();

        for (Inventario inv : inventarios) {
            if (inv.getStatus() == StatusInventario.FINALIZADO) finalizados++;
            else if (inv.getStatus() != StatusInventario.CANCELADO) ativos++;

            for (ItemInventario item : itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inv.getId())) {
                totalItens++;
                if (item.getStatus() == StatusInventarioItem.VALIDADO && item.getQuantidadeValidada() != null) {
                    validados++;
                    int diff = item.getQuantidadeValidada() - item.getQuantidadeSistema();
                    if (diff < 0) faltas += Math.abs(diff);
                    else if (diff > 0) sobras += diff;
                    else semDivergencia++;
                }
                if (recentes.size() < LIMITE_ITENS_RECENTES) {
                    recentes.add(new ItemDashboardResumoResult(
                            inv.getId(), inv.getDescricao(), item.getNome(),
                            item.getEndereco(), item.getStatus().name()
                    ));
                }
            }
        }

        int pendentes = totalItens - validados;
        int progresso = totalItens > 0 ? Math.round((validados * 100f) / totalItens) : 0;
        int acuracidade = validados > 0 ? Math.round((semDivergencia * 100f) / validados) : 0;

        return new DashboardResumoResult(
                clienteId, ativos, finalizados, totalItens, validados, pendentes,
                faltas, sobras, progresso, acuracidade, recentes
        );
    }
}

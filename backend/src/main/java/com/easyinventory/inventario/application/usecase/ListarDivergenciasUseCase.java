package com.easyinventory.inventario.application.usecase;

import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.api.dto.DivergenciaItemResponse;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ListarDivergenciasUseCase {

    private final ValidatorInventario validatorInventario;
    private final InventarioItemRepository inventarioItemRepository;
    private final ContagemRepository contagemRepository;
    private final ContagemItemRepository contagemItemRepository;

    public ListarDivergenciasUseCase(
            ValidatorInventario validatorInventario,
            InventarioItemRepository inventarioItemRepository,
            ContagemRepository contagemRepository,
            ContagemItemRepository contagemItemRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.inventarioItemRepository = inventarioItemRepository;
        this.contagemRepository = contagemRepository;
        this.contagemItemRepository = contagemItemRepository;
    }

    @Transactional(readOnly = true)
    public List<DivergenciaItemResponse> executar(UUID inventarioId, UUID usuarioId) {
        validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<InventarioItem> itens = inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId);
        Map<UUID, Map<Short, Integer>> historico = carregarHistorico(inventarioId);

        return itens.stream()
                .map(item -> mapear(item, historico.getOrDefault(item.getId(), Map.of())))
                .toList();
    }

    private DivergenciaItemResponse mapear(InventarioItem item, Map<Short, Integer> rodadas) {
        Integer diferenca = item.getQuantidadeValidada() != null
                ? item.getQuantidadeValidada() - item.getQuantidadeOriginal()
                : null;
        return new DivergenciaItemResponse(
                item.getId(),
                item.getDescricaoSnapshot(),
                item.getQuantidadeOriginal(),
                rodadas.get((short) 1),
                rodadas.get((short) 2),
                rodadas.get((short) 3),
                item.getQuantidadeValidada(),
                diferenca,
                item.getEtapaAtual(),
                item.getEtapaValidacao(),
                item.getStatus().name()
        );
    }

    private Map<UUID, Map<Short, Integer>> carregarHistorico(UUID inventarioId) {
        Map<UUID, Map<Short, Integer>> historico = new HashMap<>();
        for (Contagem c : contagemRepository.findByInventarioIdOrderByNumeroEtapaAsc(inventarioId)) {
            for (ContagemItem ci : contagemItemRepository.findByContagemId(c.getId())) {
                if (ci.getQuantidadeContada() != null) {
                    historico.computeIfAbsent(ci.getInventarioItemId(), k -> new HashMap<>())
                            .put(c.getNumeroEtapa(), ci.getQuantidadeContada());
                }
            }
        }
        return historico;
    }
}

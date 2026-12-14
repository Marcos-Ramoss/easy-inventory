package com.easyinventory.inventario.application.usecase;

import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class ListarDivergenciasUseCase {

    private final ValidatorInventario validatorInventario;
    private final ItemInventarioRepository itemInventarioRepository;
    private final ContagemRepository contagemRepository;

    public ListarDivergenciasUseCase(
            ValidatorInventario validatorInventario,
            ItemInventarioRepository itemInventarioRepository,
            ContagemRepository contagemRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.itemInventarioRepository = itemInventarioRepository;
        this.contagemRepository = contagemRepository;
    }

    @Transactional(readOnly = true)
    public List<DivergenciaItemResult> executar(UUID inventarioId, UUID usuarioId) {
        validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<ItemInventario> itens = itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId);
        Map<UUID, Map<Short, Integer>> historico = carregarHistorico(inventarioId);

        return itens.stream()
                .map(item -> mapear(item, historico.getOrDefault(item.getId(), Map.of())))
                .toList();
    }

    private DivergenciaItemResult mapear(ItemInventario item, Map<Short, Integer> rodadas) {
        Integer diferenca = item.getQuantidadeValidada() != null
                ? item.getQuantidadeValidada() - item.getQuantidadeSistema()
                : null;
        return new DivergenciaItemResult(
                item,
                rodadas.get((short) 1),
                rodadas.get((short) 2),
                rodadas.get((short) 3),
                diferenca
        );
    }

    private Map<UUID, Map<Short, Integer>> carregarHistorico(UUID inventarioId) {
        Map<UUID, Map<Short, Integer>> historico = new HashMap<>();
        for (Contagem c : contagemRepository.findByInventarioId(inventarioId)) {
            if (c.getQuantidade() != null) {
                historico.computeIfAbsent(c.getItemInventarioId(), k -> new HashMap<>())
                        .put(c.getNumeroContagem(), c.getQuantidade());
            }
        }
        return historico;
    }
}

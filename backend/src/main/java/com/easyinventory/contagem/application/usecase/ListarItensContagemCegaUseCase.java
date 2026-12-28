package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.ItemContagemCegaResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Service
public class ListarItensContagemCegaUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemRepository contagemRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public ListarItensContagemCegaUseCase(
            ValidatorContagem validatorContagem,
            ContagemRepository contagemRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemRepository = contagemRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<ItemContagemCegaResult> executar(UUID rodadaId, UUID usuarioId) {
        ContagemRodada rodada = validatorContagem.validarRodadaExistente(rodadaId);
        validatorContagem.validarAcessoOperadorNaRodada(rodada, usuarioId);

        List<Contagem> meusItens = contagemRepository.findByRodadaIdAndUsuarioId(rodadaId, usuarioId);
        List<Contagem> resultado = new ArrayList<>(meusItens);

        if (!rodada.isFechada()) {
            Map<UUID, Set<UUID>> anteriores = validatorContagem
                    .carregarOperadoresAnterioresPorItem(rodada.getInventarioId(), rodada.getNumeroContagem());
            List<Contagem> disponiveis = contagemRepository.findByRodadaIdAndUsuarioIdIsNull(rodadaId).stream()
                    .filter(c -> !anteriores.getOrDefault(c.getItemInventarioId(), Set.of()).contains(usuarioId))
                    .toList();
            resultado.addAll(disponiveis);
        }

        return resultado.stream()
                .map(this::mapearItemCego)
                .toList();
    }

    private ItemContagemCegaResult mapearItemCego(Contagem contagem) {
        ItemInventario item = itemInventarioRepository.findById(contagem.getItemInventarioId()).orElseThrow();
        return new ItemContagemCegaResult(contagem, item, contagem.getUsuarioId() == null);
    }
}

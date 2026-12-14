package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.ItemContagemCegaResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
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
        validatorContagem.validarOperadorNaRodada(rodadaId, usuarioId);
        List<Contagem> linhas = contagemRepository.findByRodadaIdAndUsuarioId(rodadaId, usuarioId);
        return linhas.stream()
                .map(this::mapearItemCego)
                .toList();
    }

    private ItemContagemCegaResult mapearItemCego(Contagem contagem) {
        ItemInventario item = itemInventarioRepository.findById(contagem.getItemInventarioId()).orElseThrow();
        return new ItemContagemCegaResult(contagem, item);
    }
}

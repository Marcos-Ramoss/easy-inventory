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

import java.util.UUID;

@Service
public class PegarItemContagemUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemRepository contagemRepository;
    private final ItemInventarioRepository itemInventarioRepository;

    public PegarItemContagemUseCase(
            ValidatorContagem validatorContagem,
            ContagemRepository contagemRepository,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemRepository = contagemRepository;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional
    public ItemContagemCegaResult executar(UUID rodadaId, UUID contagemId, UUID usuarioId) {
        ContagemRodada rodada = validatorContagem.validarRodadaAberta(rodadaId);
        validatorContagem.validarAcessoOperadorNaRodada(rodada, usuarioId);
        validatorContagem.garantirOperadorNaRodada(rodadaId, usuarioId);

        Contagem item = validatorContagem.validarItemDisponivelParaPegar(rodada, contagemId, usuarioId);
        if (item.getUsuarioId() == null) {
            item.atribuirOperador(usuarioId);
            item = contagemRepository.saveAndFlush(item);
        }

        ItemInventario itemInventario = itemInventarioRepository.findById(item.getItemInventarioId()).orElseThrow();
        return new ItemContagemCegaResult(item, itemInventario, false);
    }
}

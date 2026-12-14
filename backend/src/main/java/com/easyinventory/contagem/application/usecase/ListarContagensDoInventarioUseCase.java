package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.ContagemEtapaResumoResult;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarContagensDoInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final ContagemRodadaRepository contagemRodadaRepository;
    private final ContagemRepository contagemRepository;

    public ListarContagensDoInventarioUseCase(
            ValidatorInventario validatorInventario,
            ContagemRodadaRepository contagemRodadaRepository,
            ContagemRepository contagemRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.contagemRodadaRepository = contagemRodadaRepository;
        this.contagemRepository = contagemRepository;
    }

    @Transactional(readOnly = true)
    public List<ContagemEtapaResumoResult> executar(UUID inventarioId, UUID usuarioId) {
        validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        return contagemRodadaRepository.findByInventarioIdOrderByNumeroContagemAsc(inventarioId).stream()
                .map(this::mapearResumo)
                .toList();
    }

    private ContagemEtapaResumoResult mapearResumo(ContagemRodada rodada) {
        List<Contagem> itens = contagemRepository.findByRodadaId(rodada.getId());
        int contados = (int) itens.stream().filter(i -> i.getQuantidade() != null).count();
        int atribuidos = (int) itens.stream().filter(i -> i.getUsuarioId() != null).count();
        return new ContagemEtapaResumoResult(rodada, itens.size(), contados, atribuidos);
    }
}

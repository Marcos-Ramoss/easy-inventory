package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.MinhaContagemResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class FinalizarContagemOperadorUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemOperadorRepository contagemOperadorRepository;
    private final ContagemRepository contagemRepository;
    private final InventarioRepository inventarioRepository;

    public FinalizarContagemOperadorUseCase(
            ValidatorContagem validatorContagem,
            ContagemOperadorRepository contagemOperadorRepository,
            ContagemRepository contagemRepository,
            InventarioRepository inventarioRepository
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemOperadorRepository = contagemOperadorRepository;
        this.contagemRepository = contagemRepository;
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional
    public MinhaContagemResult executar(UUID rodadaId, UUID usuarioId) {
        ContagemRodada rodada = validatorContagem.validarRodadaAberta(rodadaId);
        ContagemOperador operador = validatorContagem.validarOperadorNaRodada(rodadaId, usuarioId);

        List<Contagem> meusItens = contagemRepository.findByRodadaIdAndUsuarioId(rodadaId, usuarioId);
        validatorContagem.validarTodosItensContados(meusItens);

        operador.finalizar(OffsetDateTime.now());
        contagemOperadorRepository.save(operador);

        Inventario inventario = inventarioRepository.findById(rodada.getInventarioId()).orElseThrow();
        return new MinhaContagemResult(rodada, operador, inventario, meusItens.size(), meusItens.size());
    }
}

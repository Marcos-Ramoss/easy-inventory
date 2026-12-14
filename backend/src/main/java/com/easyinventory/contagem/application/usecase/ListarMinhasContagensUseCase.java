package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.MinhaContagemResult;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarMinhasContagensUseCase {

    private final ContagemOperadorRepository contagemOperadorRepository;
    private final ContagemRodadaRepository contagemRodadaRepository;
    private final ContagemRepository contagemRepository;
    private final InventarioRepository inventarioRepository;

    public ListarMinhasContagensUseCase(
            ContagemOperadorRepository contagemOperadorRepository,
            ContagemRodadaRepository contagemRodadaRepository,
            ContagemRepository contagemRepository,
            InventarioRepository inventarioRepository
    ) {
        this.contagemOperadorRepository = contagemOperadorRepository;
        this.contagemRodadaRepository = contagemRodadaRepository;
        this.contagemRepository = contagemRepository;
        this.inventarioRepository = inventarioRepository;
    }

    @Transactional(readOnly = true)
    public List<MinhaContagemResult> executar(UUID usuarioId) {
        return contagemOperadorRepository.findByUsuarioId(usuarioId).stream()
                .map(op -> montarResumo(op, usuarioId))
                .toList();
    }

    private MinhaContagemResult montarResumo(ContagemOperador operador, UUID usuarioId) {
        ContagemRodada rodada = contagemRodadaRepository.findById(operador.getRodadaId()).orElseThrow();
        Inventario inventario = inventarioRepository.findById(rodada.getInventarioId()).orElseThrow();
        long total = contagemRepository.countByRodadaIdAndUsuarioId(rodada.getId(), usuarioId);
        long contados = contagemRepository.countByRodadaIdAndUsuarioIdAndQuantidadeIsNotNull(rodada.getId(), usuarioId);
        return new MinhaContagemResult(rodada, operador, inventario, total, contados);
    }
}

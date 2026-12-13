package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.MinhaContagemResponse;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.infrastructure.repository.AtribuicaoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarMinhasContagensUseCase {

    private final AtribuicaoRepository atribuicaoRepository;
    private final ContagemRepository contagemRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final InventarioRepository inventarioRepository;
    private final ContagemMapper contagemMapper;

    public ListarMinhasContagensUseCase(
            AtribuicaoRepository atribuicaoRepository,
            ContagemRepository contagemRepository,
            ContagemItemRepository contagemItemRepository,
            InventarioRepository inventarioRepository,
            ContagemMapper contagemMapper
    ) {
        this.atribuicaoRepository = atribuicaoRepository;
        this.contagemRepository = contagemRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.inventarioRepository = inventarioRepository;
        this.contagemMapper = contagemMapper;
    }

    @Transactional(readOnly = true)
    public List<MinhaContagemResponse> executar(UUID usuarioId) {
        return atribuicaoRepository.findByUsuarioId(usuarioId).stream()
                .map(this::montarResumo)
                .toList();
    }

    private MinhaContagemResponse montarResumo(Atribuicao atribuicao) {
        Contagem contagem = contagemRepository.findById(atribuicao.getContagemId()).orElseThrow();
        Inventario inventario = inventarioRepository.findById(contagem.getInventarioId()).orElseThrow();
        long total = contagemItemRepository.countByAtribuicaoId(atribuicao.getId());
        long contados = contagemItemRepository.countByAtribuicaoIdAndQuantidadeContadaIsNotNull(atribuicao.getId());
        return contagemMapper.toMinhaContagemResponse(contagem, atribuicao, inventario, total, contados);
    }
}

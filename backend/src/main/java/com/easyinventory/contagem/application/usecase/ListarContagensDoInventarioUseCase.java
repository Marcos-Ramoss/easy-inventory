package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.ContagemEtapaResumoResponse;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarContagensDoInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final ContagemRepository contagemRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final ContagemMapper contagemMapper;

    public ListarContagensDoInventarioUseCase(
            ValidatorInventario validatorInventario,
            ContagemRepository contagemRepository,
            ContagemItemRepository contagemItemRepository,
            ContagemMapper contagemMapper
    ) {
        this.validatorInventario = validatorInventario;
        this.contagemRepository = contagemRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.contagemMapper = contagemMapper;
    }

    @Transactional(readOnly = true)
    public List<ContagemEtapaResumoResponse> executar(UUID inventarioId, UUID usuarioId) {
        validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        return contagemRepository.findByInventarioIdOrderByNumeroEtapaAsc(inventarioId).stream()
                .map(this::mapearResumo)
                .toList();
    }

    private ContagemEtapaResumoResponse mapearResumo(Contagem contagem) {
        List<ContagemItem> itens = contagemItemRepository.findByContagemId(contagem.getId());
        int contados = (int) itens.stream().filter(i -> i.getQuantidadeContada() != null).count();
        int atribuidos = (int) itens.stream().filter(i -> i.getAtribuicaoId() != null).count();
        return contagemMapper.toEtapaResumoResponse(contagem, itens.size(), contados, atribuidos);
    }
}

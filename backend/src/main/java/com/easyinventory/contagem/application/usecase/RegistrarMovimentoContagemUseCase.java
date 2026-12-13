package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.MovimentoContagemResponse;
import com.easyinventory.contagem.api.dto.RegistrarMovimentoRequest;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.ContagemMovimento;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemMovimentoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class RegistrarMovimentoContagemUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemRepository contagemRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final ContagemMovimentoRepository contagemMovimentoRepository;
    private final ContagemMapper contagemMapper;

    public RegistrarMovimentoContagemUseCase(
            ValidatorContagem validatorContagem,
            ContagemRepository contagemRepository,
            ContagemItemRepository contagemItemRepository,
            ContagemMovimentoRepository contagemMovimentoRepository,
            ContagemMapper contagemMapper
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemRepository = contagemRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.contagemMovimentoRepository = contagemMovimentoRepository;
        this.contagemMapper = contagemMapper;
    }

    @Transactional
    public MovimentoContagemResponse executar(UUID contagemId, RegistrarMovimentoRequest request, UUID usuarioId) {
        Contagem contagem = validatorContagem.validarContagemAberta(contagemId);
        Atribuicao atribuicao = validatorContagem.validarAtribuicaoDoOperador(contagemId, usuarioId);
        ContagemItem item = validatorContagem.validarItemDaAtribuicao(
                contagemId,
                request.getContagemItemId(),
                atribuicao.getId()
        );

        Optional<ContagemMovimento> existente = contagemMovimentoRepository
                .findByContagemItemIdAndEventoClienteId(item.getId(), request.getEventoClienteId());
        if (existente.isPresent()) {
            return contagemMapper.toMovimentoResponse(existente.get(), item.getStatus().name(), true);
        }

        OffsetDateTime agora = OffsetDateTime.now();
        Integer anterior = item.getQuantidadeContada();
        int nova = validatorContagem.calcularNovaQuantidade(anterior, request.getTipo(), request.getQuantidadeDelta());

        contagem.iniciarSeAberta(agora);
        item.registrarContagem(nova, usuarioId, agora);

        ContagemMovimento movimento = new ContagemMovimento(
                UUID.randomUUID(),
                item.getId(),
                request.getEventoClienteId(),
                request.getTipo(),
                request.getQuantidadeDelta(),
                anterior,
                nova,
                request.getOrigem(),
                request.getMotivo(),
                usuarioId,
                agora,
                agora
        );

        contagemRepository.save(contagem);
        contagemItemRepository.save(item);
        ContagemMovimento salvo = contagemMovimentoRepository.save(movimento);

        return contagemMapper.toMovimentoResponse(salvo, item.getStatus().name(), false);
    }
}

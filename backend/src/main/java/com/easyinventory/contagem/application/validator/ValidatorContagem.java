package com.easyinventory.contagem.application.validator;

import com.easyinventory.contagem.domain.exception.ContagemEtapaFechadaException;
import com.easyinventory.contagem.domain.exception.ContagemNaoEncontradaException;
import com.easyinventory.contagem.domain.exception.ItemForaDaAtribuicaoException;
import com.easyinventory.contagem.domain.exception.ItensPendentesContagemException;
import com.easyinventory.contagem.domain.exception.QuantidadeInvalidaException;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.StatusContagem;
import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import com.easyinventory.contagem.infrastructure.repository.AtribuicaoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ValidatorContagem {

    private final ContagemRepository contagemRepository;
    private final AtribuicaoRepository atribuicaoRepository;
    private final ContagemItemRepository contagemItemRepository;

    public ValidatorContagem(
            ContagemRepository contagemRepository,
            AtribuicaoRepository atribuicaoRepository,
            ContagemItemRepository contagemItemRepository
    ) {
        this.contagemRepository = contagemRepository;
        this.atribuicaoRepository = atribuicaoRepository;
        this.contagemItemRepository = contagemItemRepository;
    }

    public Contagem validarContagemAberta(UUID contagemId) {
        Contagem contagem = contagemRepository.findById(contagemId)
                .orElseThrow(() -> new ContagemNaoEncontradaException("Etapa de contagem não encontrada."));
        if (contagem.getStatus() == StatusContagem.ENCERRADA) {
            throw new ContagemEtapaFechadaException("Esta etapa de contagem já foi encerrada.");
        }
        return contagem;
    }

    public Atribuicao validarAtribuicaoDoOperador(UUID contagemId, UUID usuarioId) {
        return atribuicaoRepository.findByContagemIdAndUsuarioId(contagemId, usuarioId)
                .orElseThrow(() -> new ItemForaDaAtribuicaoException(
                        "Usuário não possui atribuição nesta etapa de contagem."
                ));
    }

    public ContagemItem validarItemDaAtribuicao(UUID contagemId, UUID contagemItemId, UUID atribuicaoId) {
        ContagemItem item = contagemItemRepository.findByIdAndContagemId(contagemItemId, contagemId)
                .orElseThrow(() -> new ContagemNaoEncontradaException("Item de contagem não encontrado nesta etapa."));
        if (!atribuicaoId.equals(item.getAtribuicaoId())) {
            throw new ItemForaDaAtribuicaoException("Item não pertence à atribuição do operador.");
        }
        return item;
    }

    public int calcularNovaQuantidade(Integer atual, TipoMovimentoContagem tipo, int delta) {
        int base = atual != null ? atual : 0;
        int nova = switch (tipo) {
            case INCREMENTO -> base + delta;
            case DECREMENTO -> base - delta;
            case AJUSTE -> delta;
            case CONFIRMACAO_ZERO -> 0;
        };
        if (nova < 0) {
            throw new QuantidadeInvalidaException("A quantidade contada não pode ser negativa.");
        }
        return nova;
    }

    public void validarTodosItensContados(List<ContagemItem> itens) {
        if (itens.isEmpty()) {
            throw new ItensPendentesContagemException("Esta etapa não possui itens para finalizar.");
        }
        long naoContados = itens.stream().filter(i -> i.getQuantidadeContada() == null).count();
        if (naoContados > 0) {
            throw new ItensPendentesContagemException(
                    "Existem " + naoContados + " item(ns) ainda não contado(s). Registre a quantidade ou confirme zero antes de finalizar."
            );
        }
    }
}

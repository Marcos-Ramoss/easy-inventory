package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.AtribuirMultiplosOperadoresRequest;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.infrastructure.repository.AtribuicaoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class AtribuirMultiplosOperadoresUseCase {

    private static final String STATUS_ATRIBUICAO_ATIVA = "ATIVA";

    private final ValidatorContagem validatorContagem;
    private final ValidatorInventario validatorInventario;
    private final ValidatorEmpresa validatorEmpresa;
    private final AtribuicaoRepository atribuicaoRepository;
    private final ContagemItemRepository contagemItemRepository;
    private final ContagemMapper contagemMapper;

    public AtribuirMultiplosOperadoresUseCase(
            ValidatorContagem validatorContagem,
            ValidatorInventario validatorInventario,
            ValidatorEmpresa validatorEmpresa,
            AtribuicaoRepository atribuicaoRepository,
            ContagemItemRepository contagemItemRepository,
            ContagemMapper contagemMapper
    ) {
        this.validatorContagem = validatorContagem;
        this.validatorInventario = validatorInventario;
        this.validatorEmpresa = validatorEmpresa;
        this.atribuicaoRepository = atribuicaoRepository;
        this.contagemItemRepository = contagemItemRepository;
        this.contagemMapper = contagemMapper;
    }

    @Transactional
    public List<AtribuicaoResponse> executar(
            UUID contagemId,
            AtribuirMultiplosOperadoresRequest request,
            UUID solicitanteId
    ) {
        Contagem contagem = validatorContagem.validarContagemAberta(contagemId);
        Inventario inventario = validatorInventario.validarAcessoInventario(contagem.getInventarioId(), solicitanteId);

        List<UUID> usuarioIds = request.getUsuarioIds().stream().distinct().toList();
        usuarioIds.forEach(uid -> validatorEmpresa.validarAcessoEmpresa(inventario.getEmpresaId(), uid));

        List<Atribuicao> atribuicoes = usuarioIds.stream()
                .map(uid -> obterOuCriarAtribuicao(contagemId, uid))
                .toList();

        List<ContagemItem> livres = contagemItemRepository.findByContagemId(contagemId).stream()
                .filter(item -> item.getAtribuicaoId() == null)
                .toList();

        Map<UUID, Integer> contagemPorAtribuicao = distribuirEquilibrado(livres, atribuicoes);
        contagemItemRepository.saveAll(livres);

        return atribuicoes.stream()
                .map(atr -> contagemMapper.toAtribuicaoResponse(atr, contagemPorAtribuicao.getOrDefault(atr.getId(), 0)))
                .toList();
    }

    private Map<UUID, Integer> distribuirEquilibrado(List<ContagemItem> itensLivres, List<Atribuicao> atribuicoes) {
        Map<UUID, Integer> totais = new HashMap<>();
        for (int i = 0; i < itensLivres.size(); i++) {
            Atribuicao alvo = atribuicoes.get(i % atribuicoes.size());
            itensLivres.get(i).atribuir(alvo.getId());
            totais.merge(alvo.getId(), 1, Integer::sum);
        }
        return totais;
    }

    private Atribuicao obterOuCriarAtribuicao(UUID contagemId, UUID usuarioId) {
        return atribuicaoRepository.findByContagemIdAndUsuarioId(contagemId, usuarioId)
                .orElseGet(() -> atribuicaoRepository.save(new Atribuicao(
                        UUID.randomUUID(),
                        contagemId,
                        usuarioId,
                        null,
                        STATUS_ATRIBUICAO_ATIVA
                )));
    }
}

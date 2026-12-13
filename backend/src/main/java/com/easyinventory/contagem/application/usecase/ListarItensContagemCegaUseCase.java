package com.easyinventory.contagem.application.usecase;

import com.easyinventory.catalogo.domain.model.ProdutoCodigo;
import com.easyinventory.catalogo.infrastructure.repository.ProdutoCodigoRepository;
import com.easyinventory.contagem.api.dto.ItemContagemCegaResponse;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.empresa.domain.model.LocalEstoque;
import com.easyinventory.empresa.infrastructure.repository.LocalEstoqueRepository;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarItensContagemCegaUseCase {

    private final ValidatorContagem validatorContagem;
    private final ContagemItemRepository contagemItemRepository;
    private final InventarioItemRepository inventarioItemRepository;
    private final ProdutoCodigoRepository produtoCodigoRepository;
    private final LocalEstoqueRepository localEstoqueRepository;
    private final ContagemMapper contagemMapper;

    public ListarItensContagemCegaUseCase(
            ValidatorContagem validatorContagem,
            ContagemItemRepository contagemItemRepository,
            InventarioItemRepository inventarioItemRepository,
            ProdutoCodigoRepository produtoCodigoRepository,
            LocalEstoqueRepository localEstoqueRepository,
            ContagemMapper contagemMapper
    ) {
        this.validatorContagem = validatorContagem;
        this.contagemItemRepository = contagemItemRepository;
        this.inventarioItemRepository = inventarioItemRepository;
        this.produtoCodigoRepository = produtoCodigoRepository;
        this.localEstoqueRepository = localEstoqueRepository;
        this.contagemMapper = contagemMapper;
    }

    @Transactional(readOnly = true)
    public List<ItemContagemCegaResponse> executar(UUID contagemId, UUID usuarioId) {
        Atribuicao atribuicao = validatorContagem.validarAtribuicaoDoOperador(contagemId, usuarioId);
        List<ContagemItem> itens = contagemItemRepository.findByContagemIdAndAtribuicaoId(contagemId, atribuicao.getId());
        return itens.stream()
                .map(this::mapearItemCego)
                .toList();
    }

    private ItemContagemCegaResponse mapearItemCego(ContagemItem contagemItem) {
        InventarioItem invItem = inventarioItemRepository.findById(contagemItem.getInventarioItemId()).orElseThrow();
        String codigoBarras = produtoCodigoRepository.findByProdutoId(invItem.getProdutoId()).stream()
                .map(ProdutoCodigo::getCodigoBarras)
                .findFirst()
                .orElse("");
        String local = invItem.getLocalId() != null
                ? localEstoqueRepository.findById(invItem.getLocalId()).map(LocalEstoque::getCodigo).orElse("")
                : "";
        return contagemMapper.toItemCegoResponse(contagemItem, invItem, codigoBarras, local);
    }
}

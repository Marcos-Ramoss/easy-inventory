package com.easyinventory.importacao.application.usecase;

import com.easyinventory.catalogo.domain.model.Produto;
import com.easyinventory.catalogo.domain.model.ProdutoCodigo;
import com.easyinventory.catalogo.infrastructure.repository.ProdutoCodigoRepository;
import com.easyinventory.catalogo.infrastructure.repository.ProdutoRepository;
import com.easyinventory.empresa.domain.model.LocalEstoque;
import com.easyinventory.empresa.infrastructure.repository.LocalEstoqueRepository;
import com.easyinventory.importacao.api.dto.ImportacaoConfirmacaoResponse;
import com.easyinventory.importacao.application.mapper.ImportacaoMapper;
import com.easyinventory.importacao.application.validator.ValidatorImportacao;
import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.Importacao;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.domain.model.StatusImportacao;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import com.easyinventory.importacao.infrastructure.repository.ImportacaoRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ConfirmarImportacaoUseCase {

    private static final String STATUS_PRODUTO_ATIVO = "ATIVO";

    private final ValidatorInventario validatorInventario;
    private final ValidatorImportacao validatorImportacao;
    private final LeitorPlanilhaResolver leitorPlanilhaResolver;
    private final ImportacaoRepository importacaoRepository;
    private final ImportacaoMapper importacaoMapper;
    private final ProdutoRepository produtoRepository;
    private final ProdutoCodigoRepository produtoCodigoRepository;
    private final LocalEstoqueRepository localEstoqueRepository;
    private final InventarioItemRepository inventarioItemRepository;

    public ConfirmarImportacaoUseCase(
            ValidatorInventario validatorInventario,
            ValidatorImportacao validatorImportacao,
            LeitorPlanilhaResolver leitorPlanilhaResolver,
            ImportacaoRepository importacaoRepository,
            ImportacaoMapper importacaoMapper,
            ProdutoRepository produtoRepository,
            ProdutoCodigoRepository produtoCodigoRepository,
            LocalEstoqueRepository localEstoqueRepository,
            InventarioItemRepository inventarioItemRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.validatorImportacao = validatorImportacao;
        this.leitorPlanilhaResolver = leitorPlanilhaResolver;
        this.importacaoRepository = importacaoRepository;
        this.importacaoMapper = importacaoMapper;
        this.produtoRepository = produtoRepository;
        this.produtoCodigoRepository = produtoCodigoRepository;
        this.localEstoqueRepository = localEstoqueRepository;
        this.inventarioItemRepository = inventarioItemRepository;
    }

    @Transactional
    public ImportacaoConfirmacaoResponse executar(UUID inventarioId, MultipartFile arquivo, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        validatorInventario.validarPermiteImportacao(inventario);
        validatorImportacao.validarArquivo(arquivo);

        byte[] bytes = lerBytes(arquivo);
        List<LinhaPlanilhaLida> linhas = leitorPlanilhaResolver.ler(
                arquivo.getOriginalFilename(),
                new ByteArrayInputStream(bytes)
        );
        validatorImportacao.validarLinhasParaConfirmacao(linhas);

        inventarioItemRepository.deleteByInventarioId(inventarioId);
        List<InventarioItem> itens = linhas.stream()
                .map(linha -> criarInventarioItem(inventario, linha))
                .toList();
        inventarioItemRepository.saveAll(itens);

        Importacao importacao = registrarImportacao(inventarioId, arquivo.getOriginalFilename(), bytes, linhas.size(), usuarioId);
        return importacaoMapper.toConfirmacaoResponse(importacao);
    }

    private InventarioItem criarInventarioItem(Inventario inventario, LinhaPlanilhaLida linha) {
        UUID produtoId = resolverProduto(inventario.getEmpresaId(), linha);
        UUID localId = resolverLocal(inventario.getEstoqueId(), linha.getLocal());

        return new InventarioItem(
                UUID.randomUUID(),
                inventario.getId(),
                produtoId,
                localId,
                linha.getProduto(),
                linha.getQuantidadeEsperada(),
                StatusInventarioItem.PENDENTE
        );
    }

    private UUID resolverProduto(UUID empresaId, LinhaPlanilhaLida linha) {
        return produtoCodigoRepository.findByEmpresaIdAndCodigoBarras(empresaId, linha.getCodigoBarras())
                .map(ProdutoCodigo::getProdutoId)
                .orElseGet(() -> criarProdutoECodigo(empresaId, linha));
    }

    private UUID criarProdutoECodigo(UUID empresaId, LinhaPlanilhaLida linha) {
        String sku = linha.getSku().isEmpty() ? null : linha.getSku();
        Produto produto = produtoRepository.save(new Produto(
                UUID.randomUUID(),
                empresaId,
                sku,
                linha.getProduto(),
                STATUS_PRODUTO_ATIVO
        ));
        produtoCodigoRepository.save(new ProdutoCodigo(
                UUID.randomUUID(),
                produto.getId(),
                empresaId,
                linha.getCodigoBarras()
        ));
        return produto.getId();
    }

    private UUID resolverLocal(UUID estoqueId, String codigoLocal) {
        if (codigoLocal == null || codigoLocal.isBlank()) {
            return null;
        }
        return localEstoqueRepository.findByEstoqueIdAndCodigoIgnoreCase(estoqueId, codigoLocal)
                .map(LocalEstoque::getId)
                .orElseGet(() -> localEstoqueRepository.save(
                        new LocalEstoque(UUID.randomUUID(), estoqueId, codigoLocal, codigoLocal)
                ).getId());
    }

    private Importacao registrarImportacao(
            UUID inventarioId,
            String nomeArquivo,
            byte[] bytes,
            int totalLinhas,
            UUID usuarioId
    ) {
        String hash = leitorPlanilhaResolver.calcularSha256(bytes);
        Importacao importacao = new Importacao(
                UUID.randomUUID(),
                inventarioId,
                nomeArquivo != null ? nomeArquivo : "planilha.xlsx",
                hash,
                StatusImportacao.CONFIRMADA,
                totalLinhas,
                null,
                usuarioId,
                OffsetDateTime.now()
        );
        return importacaoRepository.save(importacao);
    }

    private byte[] lerBytes(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException ex) {
            throw new PlanilhaInvalidaException("Erro ao ler o conteúdo do arquivo enviado.");
        }
    }
}

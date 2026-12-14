package com.easyinventory.importacao.application.usecase;

import com.easyinventory.importacao.application.command.ImportarPlanilhaCommand;
import com.easyinventory.importacao.application.result.ImportacaoConfirmacaoResult;
import com.easyinventory.importacao.application.validator.ValidatorImportacao;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class ConfirmarImportacaoUseCase {

    private final ValidatorInventario validatorInventario;
    private final ValidatorImportacao validatorImportacao;
    private final LeitorPlanilhaResolver leitorPlanilhaResolver;
    private final ItemInventarioRepository itemInventarioRepository;

    public ConfirmarImportacaoUseCase(
            ValidatorInventario validatorInventario,
            ValidatorImportacao validatorImportacao,
            LeitorPlanilhaResolver leitorPlanilhaResolver,
            ItemInventarioRepository itemInventarioRepository
    ) {
        this.validatorInventario = validatorInventario;
        this.validatorImportacao = validatorImportacao;
        this.leitorPlanilhaResolver = leitorPlanilhaResolver;
        this.itemInventarioRepository = itemInventarioRepository;
    }

    @Transactional
    public ImportacaoConfirmacaoResult executar(ImportarPlanilhaCommand command) {
        Inventario inventario = validatorInventario.validarAcessoInventario(
                command.getInventarioId(), command.getUsuarioId());
        validatorInventario.validarPermiteImportacao(inventario);
        validatorImportacao.validarArquivo(command.getNomeArquivo(), command.getConteudo());

        List<LinhaPlanilhaLida> linhas = leitorPlanilhaResolver.ler(
                command.getNomeArquivo(),
                new ByteArrayInputStream(command.getConteudo())
        );
        validatorImportacao.validarLinhasParaConfirmacao(linhas);

        itemInventarioRepository.deleteByInventarioId(command.getInventarioId());
        List<ItemInventario> itens = linhas.stream()
                .map(linha -> criarItemInventario(command.getInventarioId(), linha))
                .toList();
        itemInventarioRepository.saveAll(itens);

        String hash = leitorPlanilhaResolver.calcularSha256(command.getConteudo());
        return new ImportacaoConfirmacaoResult(
                command.getInventarioId(),
                itens.size(),
                hash,
                OffsetDateTime.now()
        );
    }

    private ItemInventario criarItemInventario(UUID inventarioId, LinhaPlanilhaLida linha) {
        return new ItemInventario(
                UUID.randomUUID(),
                inventarioId,
                linha.getCodigo(),
                linha.getSku().isEmpty() ? null : linha.getSku(),
                linha.getNome(),
                linha.getQuantidadeSistema(),
                linha.getUnidadeMedida().isEmpty() ? null : linha.getUnidadeMedida(),
                linha.getEndereco().isEmpty() ? null : linha.getEndereco(),
                linha.getLinha(),
                StatusInventarioItem.PENDENTE
        );
    }
}

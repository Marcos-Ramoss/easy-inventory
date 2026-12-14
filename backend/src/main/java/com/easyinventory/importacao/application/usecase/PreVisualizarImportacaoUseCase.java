package com.easyinventory.importacao.application.usecase;

import com.easyinventory.importacao.application.command.ImportarPlanilhaCommand;
import com.easyinventory.importacao.application.result.ImportacaoPreviewResult;
import com.easyinventory.importacao.application.validator.ValidatorImportacao;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;
import java.util.List;

@Service
public class PreVisualizarImportacaoUseCase {

    private final ValidatorInventario validatorInventario;
    private final ValidatorImportacao validatorImportacao;
    private final LeitorPlanilhaResolver leitorPlanilhaResolver;

    public PreVisualizarImportacaoUseCase(
            ValidatorInventario validatorInventario,
            ValidatorImportacao validatorImportacao,
            LeitorPlanilhaResolver leitorPlanilhaResolver
    ) {
        this.validatorInventario = validatorInventario;
        this.validatorImportacao = validatorImportacao;
        this.leitorPlanilhaResolver = leitorPlanilhaResolver;
    }

    @Transactional(readOnly = true)
    public ImportacaoPreviewResult executar(ImportarPlanilhaCommand command) {
        Inventario inventario = validatorInventario.validarAcessoInventario(
                command.getInventarioId(), command.getUsuarioId());
        validatorInventario.validarPermiteImportacao(inventario);
        validatorImportacao.validarArquivo(command.getNomeArquivo(), command.getConteudo());

        String hash = leitorPlanilhaResolver.calcularSha256(command.getConteudo());
        List<LinhaPlanilhaLida> linhas = leitorPlanilhaResolver.ler(
                command.getNomeArquivo(),
                new ByteArrayInputStream(command.getConteudo())
        );

        return new ImportacaoPreviewResult(command.getInventarioId(), command.getNomeArquivo(), hash, linhas);
    }
}

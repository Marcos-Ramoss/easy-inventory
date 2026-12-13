package com.easyinventory.importacao.application.usecase;

import com.easyinventory.importacao.api.dto.ImportacaoPreviewResponse;
import com.easyinventory.importacao.application.mapper.ImportacaoMapper;
import com.easyinventory.importacao.application.validator.ValidatorImportacao;
import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Service
public class PreVisualizarImportacaoUseCase {

    private final ValidatorInventario validatorInventario;
    private final ValidatorImportacao validatorImportacao;
    private final LeitorPlanilhaResolver leitorPlanilhaResolver;
    private final ImportacaoMapper importacaoMapper;

    public PreVisualizarImportacaoUseCase(
            ValidatorInventario validatorInventario,
            ValidatorImportacao validatorImportacao,
            LeitorPlanilhaResolver leitorPlanilhaResolver,
            ImportacaoMapper importacaoMapper
    ) {
        this.validatorInventario = validatorInventario;
        this.validatorImportacao = validatorImportacao;
        this.leitorPlanilhaResolver = leitorPlanilhaResolver;
        this.importacaoMapper = importacaoMapper;
    }

    @Transactional(readOnly = true)
    public ImportacaoPreviewResponse executar(UUID inventarioId, MultipartFile arquivo, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        validatorInventario.validarPermiteImportacao(inventario);
        validatorImportacao.validarArquivo(arquivo);

        byte[] bytes = lerBytes(arquivo);
        String nomeArquivo = arquivo.getOriginalFilename();
        String hash = leitorPlanilhaResolver.calcularSha256(bytes);
        List<LinhaPlanilhaLida> linhas = leitorPlanilhaResolver.ler(nomeArquivo, new ByteArrayInputStream(bytes));

        return importacaoMapper.toPreviewResponse(inventarioId, nomeArquivo, hash, linhas);
    }

    private byte[] lerBytes(MultipartFile arquivo) {
        try {
            return arquivo.getBytes();
        } catch (IOException ex) {
            throw new PlanilhaInvalidaException("Erro ao ler o conteúdo do arquivo enviado.");
        }
    }
}

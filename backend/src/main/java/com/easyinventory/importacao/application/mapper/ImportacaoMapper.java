package com.easyinventory.importacao.application.mapper;

import com.easyinventory.importacao.api.dto.ImportacaoConfirmacaoResponse;
import com.easyinventory.importacao.api.dto.ImportacaoPreviewResponse;
import com.easyinventory.importacao.api.dto.LinhaImportacaoPreviewDto;
import com.easyinventory.importacao.application.command.ImportarPlanilhaCommand;
import com.easyinventory.importacao.application.result.ImportacaoConfirmacaoResult;
import com.easyinventory.importacao.application.result.ImportacaoPreviewResult;
import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Component
public class ImportacaoMapper {

    public ImportarPlanilhaCommand toCommand(UUID inventarioId, MultipartFile arquivo, UUID usuarioId) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new PlanilhaInvalidaException("Selecione um arquivo válido (.xlsx, .xls ou .csv).");
        }
        try {
            return new ImportarPlanilhaCommand(
                    inventarioId,
                    arquivo.getOriginalFilename(),
                    arquivo.getBytes(),
                    usuarioId
            );
        } catch (IOException ex) {
            throw new PlanilhaInvalidaException("Erro ao ler o conteúdo do arquivo enviado.");
        }
    }

    public LinhaImportacaoPreviewDto toLinhaPreviewDto(LinhaPlanilhaLida linha) {
        return new LinhaImportacaoPreviewDto(
                linha.getLinha(),
                linha.getCodigo(),
                linha.getSku(),
                linha.getNome(),
                linha.getQuantidadeSistema(),
                linha.getUnidadeMedida(),
                linha.getEndereco(),
                linha.isValida(),
                linha.getErro()
        );
    }

    public ImportacaoPreviewResponse toPreviewResponse(ImportacaoPreviewResult result) {
        List<LinhaPlanilhaLida> linhas = result.getLinhas();
        int validas = (int) linhas.stream().filter(LinhaPlanilhaLida::isValida).count();
        int comErro = linhas.size() - validas;
        List<LinhaImportacaoPreviewDto> linhasDto = linhas.stream()
                .map(this::toLinhaPreviewDto)
                .toList();

        return new ImportacaoPreviewResponse(
                result.getInventarioId(),
                result.getNomeArquivo(),
                result.getHashArquivo(),
                linhas.size(),
                validas,
                comErro,
                linhasDto
        );
    }

    public ImportacaoConfirmacaoResponse toConfirmacaoResponse(ImportacaoConfirmacaoResult result) {
        return new ImportacaoConfirmacaoResponse(
                result.getInventarioId(),
                result.getTotalItensImportados(),
                result.getHashArquivo(),
                result.getImportadoEm()
        );
    }
}

package com.easyinventory.importacao.application.mapper;

import com.easyinventory.importacao.api.dto.ImportacaoConfirmacaoResponse;
import com.easyinventory.importacao.api.dto.ImportacaoPreviewResponse;
import com.easyinventory.importacao.api.dto.LinhaImportacaoPreviewDto;
import com.easyinventory.importacao.domain.model.Importacao;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ImportacaoMapper {

    public LinhaImportacaoPreviewDto toLinhaPreviewDto(LinhaPlanilhaLida linha) {
        return new LinhaImportacaoPreviewDto(
                linha.getNumeroLinha(),
                linha.getCodigoBarras(),
                linha.getSku(),
                linha.getProduto(),
                linha.getQuantidadeEsperada(),
                linha.getLocal(),
                linha.isValida(),
                linha.getErro()
        );
    }

    public ImportacaoPreviewResponse toPreviewResponse(
            UUID inventarioId,
            String nomeArquivo,
            String hashArquivo,
            List<LinhaPlanilhaLida> linhas
    ) {
        int validas = (int) linhas.stream().filter(LinhaPlanilhaLida::isValida).count();
        int comErro = linhas.size() - validas;
        List<LinhaImportacaoPreviewDto> linhasDto = linhas.stream()
                .map(this::toLinhaPreviewDto)
                .toList();

        return new ImportacaoPreviewResponse(
                inventarioId,
                nomeArquivo,
                hashArquivo,
                linhas.size(),
                validas,
                comErro,
                linhasDto
        );
    }

    public ImportacaoConfirmacaoResponse toConfirmacaoResponse(Importacao importacao) {
        return new ImportacaoConfirmacaoResponse(
                importacao.getId(),
                importacao.getInventarioId(),
                importacao.getTotalLinhas(),
                importacao.getHashArquivo(),
                importacao.getCriadoEm()
        );
    }
}

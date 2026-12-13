package com.easyinventory.importacao.application.validator;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import com.easyinventory.importacao.infrastructure.leitor.LeitorPlanilhaResolver;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Component
public class ValidatorImportacao {

    private final LeitorPlanilhaResolver leitorPlanilhaResolver;

    public ValidatorImportacao(LeitorPlanilhaResolver leitorPlanilhaResolver) {
        this.leitorPlanilhaResolver = leitorPlanilhaResolver;
    }

    public void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new PlanilhaInvalidaException("Selecione um arquivo válido (.xlsx, .xls ou .csv).");
        }
        if (!leitorPlanilhaResolver.suporta(arquivo.getOriginalFilename())) {
            throw new PlanilhaInvalidaException("Formato inválido. Envie um arquivo .xlsx, .xls ou .csv.");
        }
    }

    public void validarLinhasParaConfirmacao(List<LinhaPlanilhaLida> linhas) {
        if (linhas.isEmpty()) {
            throw new PlanilhaInvalidaException("A planilha não possui linhas de dados.");
        }
        long totalErros = linhas.stream().filter(l -> !l.isValida()).count();
        if (totalErros > 0) {
            throw new PlanilhaInvalidaException(
                    "Existem " + totalErros + " linha(s) com erro na planilha. Corrija antes de confirmar."
            );
        }
    }
}

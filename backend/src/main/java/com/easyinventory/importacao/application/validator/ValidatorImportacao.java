package com.easyinventory.importacao.application.validator;

import com.easyinventory.importacao.domain.exception.PlanilhaInvalidaException;
import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Locale;

@Component
public class ValidatorImportacao {

    private static final String EXTENSAO_XLSX = ".xlsx";

    public void validarArquivo(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new PlanilhaInvalidaException("Selecione um arquivo Excel (.xlsx) válido.");
        }
        String nome = arquivo.getOriginalFilename();
        if (nome == null || !nome.toLowerCase(Locale.ROOT).endsWith(EXTENSAO_XLSX)) {
            throw new PlanilhaInvalidaException("Formato inválido. Envie um arquivo .xlsx.");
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

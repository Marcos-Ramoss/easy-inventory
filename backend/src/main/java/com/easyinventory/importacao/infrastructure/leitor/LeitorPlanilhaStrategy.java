package com.easyinventory.importacao.infrastructure.leitor;

import com.easyinventory.importacao.domain.model.LinhaPlanilhaLida;

import java.io.InputStream;
import java.util.List;

public interface LeitorPlanilhaStrategy {
    boolean suporta(String nomeArquivo);
    List<LinhaPlanilhaLida> ler(InputStream inputStream);
}

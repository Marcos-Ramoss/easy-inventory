package com.easyinventory.importacao.application.usecase;

import com.easyinventory.importacao.infrastructure.excel.GeradorPlanilhaModeloExcel;
import org.springframework.stereotype.Service;

@Service
public class GerarModeloPlanilhaUseCase {

    private final GeradorPlanilhaModeloExcel geradorPlanilhaModeloExcel;

    public GerarModeloPlanilhaUseCase(GeradorPlanilhaModeloExcel geradorPlanilhaModeloExcel) {
        this.geradorPlanilhaModeloExcel = geradorPlanilhaModeloExcel;
    }

    public byte[] executar() {
        return geradorPlanilhaModeloExcel.gerar();
    }
}

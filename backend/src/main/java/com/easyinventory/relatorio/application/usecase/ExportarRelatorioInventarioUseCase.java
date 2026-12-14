package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.application.usecase.ListarDivergenciasUseCase;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.relatorio.infrastructure.excel.GeradorRelatorioExcel;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ExportarRelatorioInventarioUseCase {

    private final ValidatorInventario validatorInventario;
    private final ListarDivergenciasUseCase listarDivergenciasUseCase;
    private final GeradorRelatorioExcel geradorRelatorioExcel;

    public ExportarRelatorioInventarioUseCase(
            ValidatorInventario validatorInventario,
            ListarDivergenciasUseCase listarDivergenciasUseCase,
            GeradorRelatorioExcel geradorRelatorioExcel
    ) {
        this.validatorInventario = validatorInventario;
        this.listarDivergenciasUseCase = listarDivergenciasUseCase;
        this.geradorRelatorioExcel = geradorRelatorioExcel;
    }

    @Transactional(readOnly = true)
    public byte[] executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        List<DivergenciaItemResult> itens = listarDivergenciasUseCase.executar(inventarioId, usuarioId);
        return geradorRelatorioExcel.gerar(inventario, itens);
    }
}

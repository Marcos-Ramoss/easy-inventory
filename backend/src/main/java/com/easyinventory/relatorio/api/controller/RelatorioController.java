package com.easyinventory.relatorio.api.controller;

import com.easyinventory.relatorio.api.dto.DashboardResumoResponse;
import com.easyinventory.relatorio.application.mapper.RelatorioMapper;
import com.easyinventory.relatorio.application.usecase.ExportarRelatorioInventarioUseCase;
import com.easyinventory.relatorio.application.usecase.ObterDashboardResumoUseCase;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class RelatorioController {

    private static final String XLSX_MEDIA_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final ObterDashboardResumoUseCase obterDashboardResumoUseCase;
    private final ExportarRelatorioInventarioUseCase exportarRelatorioInventarioUseCase;
    private final RelatorioMapper relatorioMapper;

    public RelatorioController(
            ObterDashboardResumoUseCase obterDashboardResumoUseCase,
            ExportarRelatorioInventarioUseCase exportarRelatorioInventarioUseCase,
            RelatorioMapper relatorioMapper
    ) {
        this.obterDashboardResumoUseCase = obterDashboardResumoUseCase;
        this.exportarRelatorioInventarioUseCase = exportarRelatorioInventarioUseCase;
        this.relatorioMapper = relatorioMapper;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<DashboardResumoResponse> dashboard(
            @RequestParam UUID clienteId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var resultado = obterDashboardResumoUseCase.executar(clienteId, usuarioId);
        return ResponseEntity.ok(relatorioMapper.toResponse(resultado));
    }

    @GetMapping("/inventarios/{inventarioId}/relatorios/resultado.xlsx")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<byte[]> exportarResultadoXlsx(
            @PathVariable UUID inventarioId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        byte[] arquivo = exportarRelatorioInventarioUseCase.executar(inventarioId, usuarioId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"resultado-inventario.xlsx\"")
                .contentType(MediaType.parseMediaType(XLSX_MEDIA_TYPE))
                .body(arquivo);
    }
}

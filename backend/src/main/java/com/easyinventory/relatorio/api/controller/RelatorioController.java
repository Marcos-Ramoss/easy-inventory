package com.easyinventory.relatorio.api.controller;

import com.easyinventory.relatorio.api.dto.ConfiguracaoPdfResponse;
import com.easyinventory.relatorio.api.dto.DashboardResumoResponse;
import com.easyinventory.relatorio.api.dto.SalvarConfiguracaoPdfRequest;
import com.easyinventory.relatorio.application.mapper.RelatorioMapper;
import com.easyinventory.relatorio.application.usecase.ExportarRelatorioInventarioUseCase;
import com.easyinventory.relatorio.application.usecase.ExportarRelatorioPdfUseCase;
import com.easyinventory.relatorio.application.usecase.ObterConfiguracaoPdfUseCase;
import com.easyinventory.relatorio.application.usecase.ObterDashboardResumoUseCase;
import com.easyinventory.relatorio.application.usecase.SalvarConfiguracaoPdfUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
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
    private final ExportarRelatorioPdfUseCase exportarRelatorioPdfUseCase;
    private final ObterConfiguracaoPdfUseCase obterConfiguracaoPdfUseCase;
    private final SalvarConfiguracaoPdfUseCase salvarConfiguracaoPdfUseCase;
    private final RelatorioMapper relatorioMapper;

    public RelatorioController(
            ObterDashboardResumoUseCase obterDashboardResumoUseCase,
            ExportarRelatorioInventarioUseCase exportarRelatorioInventarioUseCase,
            ExportarRelatorioPdfUseCase exportarRelatorioPdfUseCase,
            ObterConfiguracaoPdfUseCase obterConfiguracaoPdfUseCase,
            SalvarConfiguracaoPdfUseCase salvarConfiguracaoPdfUseCase,
            RelatorioMapper relatorioMapper
    ) {
        this.obterDashboardResumoUseCase = obterDashboardResumoUseCase;
        this.exportarRelatorioInventarioUseCase = exportarRelatorioInventarioUseCase;
        this.exportarRelatorioPdfUseCase = exportarRelatorioPdfUseCase;
        this.obterConfiguracaoPdfUseCase = obterConfiguracaoPdfUseCase;
        this.salvarConfiguracaoPdfUseCase = salvarConfiguracaoPdfUseCase;
        this.relatorioMapper = relatorioMapper;
    }

    @GetMapping("/dashboard")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<DashboardResumoResponse> dashboard(
            @RequestParam UUID clienteId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var resultado = obterDashboardResumoUseCase.executar(clienteId, usuarioId);
        return ResponseEntity.ok(relatorioMapper.toResponse(resultado));
    }

    @GetMapping("/inventarios/{inventarioId}/relatorios/resultado.xlsx")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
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

    @GetMapping("/inventarios/{inventarioId}/relatorios/resultado.pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<byte[]> exportarResultadoPdf(
            @PathVariable UUID inventarioId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        byte[] arquivo = exportarRelatorioPdfUseCase.executar(inventarioId, usuarioId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"relatorio-inventario.pdf\"")
                .contentType(MediaType.APPLICATION_PDF)
                .body(arquivo);
    }

    @GetMapping("/clientes/{clienteId}/configuracao-pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<ConfiguracaoPdfResponse> obterConfiguracaoPdf(
            @PathVariable UUID clienteId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var config = obterConfiguracaoPdfUseCase.executar(clienteId, usuarioId);
        return ResponseEntity.ok(relatorioMapper.toResponse(config));
    }

    @PutMapping("/clientes/{clienteId}/configuracao-pdf")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<ConfiguracaoPdfResponse> salvarConfiguracaoPdf(
            @PathVariable UUID clienteId,
            @Valid @RequestBody SalvarConfiguracaoPdfRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var config = salvarConfiguracaoPdfUseCase.executar(
                relatorioMapper.toCommand(clienteId, request, usuarioId));
        return ResponseEntity.ok(relatorioMapper.toResponse(config));
    }
}

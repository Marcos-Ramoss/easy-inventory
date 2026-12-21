package com.easyinventory.importacao.api.controller;

import com.easyinventory.importacao.api.dto.ImportacaoConfirmacaoResponse;
import com.easyinventory.importacao.api.dto.ImportacaoPreviewResponse;
import com.easyinventory.importacao.application.mapper.ImportacaoMapper;
import com.easyinventory.importacao.application.usecase.ConfirmarImportacaoUseCase;
import com.easyinventory.importacao.application.usecase.GerarModeloPlanilhaUseCase;
import com.easyinventory.importacao.application.usecase.PreVisualizarImportacaoUseCase;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class ImportacaoController {

    private static final String XLSX_MEDIA_TYPE = "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet";

    private final PreVisualizarImportacaoUseCase preVisualizarImportacaoUseCase;
    private final ConfirmarImportacaoUseCase confirmarImportacaoUseCase;
    private final GerarModeloPlanilhaUseCase gerarModeloPlanilhaUseCase;
    private final ImportacaoMapper importacaoMapper;

    public ImportacaoController(
            PreVisualizarImportacaoUseCase preVisualizarImportacaoUseCase,
            ConfirmarImportacaoUseCase confirmarImportacaoUseCase,
            GerarModeloPlanilhaUseCase gerarModeloPlanilhaUseCase,
            ImportacaoMapper importacaoMapper) {
        this.preVisualizarImportacaoUseCase = preVisualizarImportacaoUseCase;
        this.confirmarImportacaoUseCase = confirmarImportacaoUseCase;
        this.gerarModeloPlanilhaUseCase = gerarModeloPlanilhaUseCase;
        this.importacaoMapper = importacaoMapper;
    }

    @GetMapping("/importacoes/modelo.xlsx")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<byte[]> baixarModelo() {
        byte[] arquivo = gerarModeloPlanilhaUseCase.executar();
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"modelo-importacao-easy-inventory.xlsx\"")
                .contentType(MediaType.parseMediaType(XLSX_MEDIA_TYPE))
                .body(arquivo);
    }

    @PostMapping(value = "/inventarios/{inventarioId}/importacoes/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<ImportacaoPreviewResponse> preview(
            @PathVariable UUID inventarioId,
            @RequestPart("arquivo") MultipartFile arquivo,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var command = importacaoMapper.toCommand(inventarioId, arquivo, usuarioId);
        var resultado = preVisualizarImportacaoUseCase.executar(command);
        return ResponseEntity.ok(importacaoMapper.toPreviewResponse(resultado));
    }

    @PostMapping(value = "/inventarios/{inventarioId}/importacoes/confirmar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<ImportacaoConfirmacaoResponse> confirmar(
            @PathVariable UUID inventarioId,
            @RequestPart("arquivo") MultipartFile arquivo,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var command = importacaoMapper.toCommand(inventarioId, arquivo, usuarioId);
        var resultado = confirmarImportacaoUseCase.executar(command);
        return ResponseEntity.ok(importacaoMapper.toConfirmacaoResponse(resultado));
    }
}

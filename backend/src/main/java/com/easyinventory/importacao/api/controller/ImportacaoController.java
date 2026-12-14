package com.easyinventory.importacao.api.controller;

import com.easyinventory.importacao.api.dto.ImportacaoConfirmacaoResponse;
import com.easyinventory.importacao.api.dto.ImportacaoPreviewResponse;
import com.easyinventory.importacao.application.mapper.ImportacaoMapper;
import com.easyinventory.importacao.application.usecase.ConfirmarImportacaoUseCase;
import com.easyinventory.importacao.application.usecase.PreVisualizarImportacaoUseCase;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/inventarios/{inventarioId}/importacoes")
public class ImportacaoController {

    private final PreVisualizarImportacaoUseCase preVisualizarImportacaoUseCase;
    private final ConfirmarImportacaoUseCase confirmarImportacaoUseCase;
    private final ImportacaoMapper importacaoMapper;

    public ImportacaoController(
            PreVisualizarImportacaoUseCase preVisualizarImportacaoUseCase,
            ConfirmarImportacaoUseCase confirmarImportacaoUseCase,
            ImportacaoMapper importacaoMapper) {
        this.preVisualizarImportacaoUseCase = preVisualizarImportacaoUseCase;
        this.confirmarImportacaoUseCase = confirmarImportacaoUseCase;
        this.importacaoMapper = importacaoMapper;
    }

    @PostMapping(value = "/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<ImportacaoPreviewResponse> preview(
            @PathVariable UUID inventarioId,
            @RequestPart("arquivo") MultipartFile arquivo,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var command = importacaoMapper.toCommand(inventarioId, arquivo, usuarioId);
        var resultado = preVisualizarImportacaoUseCase.executar(command);
        return ResponseEntity.ok(importacaoMapper.toPreviewResponse(resultado));
    }

    @PostMapping(value = "/confirmar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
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

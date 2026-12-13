package com.easyinventory.empresa.api.controller;

import com.easyinventory.empresa.api.dto.CriarEstoqueRequest;
import com.easyinventory.empresa.api.dto.EstoqueResponse;
import com.easyinventory.empresa.application.usecase.CriarEstoqueUseCase;
import com.easyinventory.empresa.application.usecase.ListarEstoquesUseCase;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/empresas/{empresaId}/estoques")
public class EstoqueController {

    private final CriarEstoqueUseCase criarEstoqueUseCase;
    private final ListarEstoquesUseCase listarEstoquesUseCase;

    public EstoqueController(
            CriarEstoqueUseCase criarEstoqueUseCase,
            ListarEstoquesUseCase listarEstoquesUseCase
    ) {
        this.criarEstoqueUseCase = criarEstoqueUseCase;
        this.listarEstoquesUseCase = listarEstoquesUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<EstoqueResponse> criar(
            @PathVariable UUID empresaId,
            @Valid @RequestBody CriarEstoqueRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(criarEstoqueUseCase.executar(empresaId, request, usuarioId));
    }

    @GetMapping
    public ResponseEntity<List<EstoqueResponse>> listar(
            @PathVariable UUID empresaId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarEstoquesUseCase.executar(empresaId, usuarioId));
    }
}

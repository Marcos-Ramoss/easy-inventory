package com.easyinventory.inventario.api.controller;

import com.easyinventory.inventario.api.dto.CriarInventarioRequest;
import com.easyinventory.inventario.api.dto.DivergenciaItemResponse;
import com.easyinventory.inventario.api.dto.InventarioDetalheResponse;
import com.easyinventory.inventario.api.dto.InventarioItemResponse;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.api.dto.ResolverExcecaoRequest;
import com.easyinventory.inventario.application.usecase.CriarInventarioUseCase;
import com.easyinventory.inventario.application.usecase.DetalharInventarioUseCase;
import com.easyinventory.inventario.application.usecase.EncerrarInventarioUseCase;
import com.easyinventory.inventario.application.usecase.ListarDivergenciasUseCase;
import com.easyinventory.inventario.application.usecase.ListarInventariosUseCase;
import com.easyinventory.inventario.application.usecase.PublicarInventarioUseCase;
import com.easyinventory.inventario.application.usecase.ResolverExcecaoItemUseCase;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioController {

    private final CriarInventarioUseCase criarInventarioUseCase;
    private final ListarInventariosUseCase listarInventariosUseCase;
    private final DetalharInventarioUseCase detalharInventarioUseCase;
    private final PublicarInventarioUseCase publicarInventarioUseCase;
    private final ListarDivergenciasUseCase listarDivergenciasUseCase;
    private final ResolverExcecaoItemUseCase resolverExcecaoItemUseCase;
    private final EncerrarInventarioUseCase encerrarInventarioUseCase;

    public InventarioController(
            CriarInventarioUseCase criarInventarioUseCase,
            ListarInventariosUseCase listarInventariosUseCase,
            DetalharInventarioUseCase detalharInventarioUseCase,
            PublicarInventarioUseCase publicarInventarioUseCase,
            ListarDivergenciasUseCase listarDivergenciasUseCase,
            ResolverExcecaoItemUseCase resolverExcecaoItemUseCase,
            EncerrarInventarioUseCase encerrarInventarioUseCase
    ) {
        this.criarInventarioUseCase = criarInventarioUseCase;
        this.listarInventariosUseCase = listarInventariosUseCase;
        this.detalharInventarioUseCase = detalharInventarioUseCase;
        this.publicarInventarioUseCase = publicarInventarioUseCase;
        this.listarDivergenciasUseCase = listarDivergenciasUseCase;
        this.resolverExcecaoItemUseCase = resolverExcecaoItemUseCase;
        this.encerrarInventarioUseCase = encerrarInventarioUseCase;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<InventarioResponse> criar(
            @Valid @RequestBody CriarInventarioRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(criarInventarioUseCase.executar(request, usuarioId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<List<InventarioResponse>> listar(
            @RequestParam UUID empresaId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarInventariosUseCase.executar(empresaId, usuarioId));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<InventarioDetalheResponse> detalhar(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(detalharInventarioUseCase.executar(id, usuarioId));
    }

    @PostMapping("/{id}/publicar")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<InventarioResponse> publicar(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(publicarInventarioUseCase.executar(id, usuarioId));
    }

    @GetMapping("/{id}/divergencias")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<List<DivergenciaItemResponse>> divergencias(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarDivergenciasUseCase.executar(id, usuarioId));
    }

    @PostMapping("/{id}/itens/{itemId}/resolver-excecao")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<InventarioItemResponse> resolverExcecao(
            @PathVariable UUID id,
            @PathVariable UUID itemId,
            @Valid @RequestBody ResolverExcecaoRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(resolverExcecaoItemUseCase.executar(id, itemId, request, usuarioId));
    }

    @PostMapping("/{id}/encerrar")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<InventarioResponse> encerrar(
            @PathVariable UUID id,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(encerrarInventarioUseCase.executar(id, usuarioId));
    }
}

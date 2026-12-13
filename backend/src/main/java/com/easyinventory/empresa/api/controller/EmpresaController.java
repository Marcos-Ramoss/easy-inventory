package com.easyinventory.empresa.api.controller;

import com.easyinventory.empresa.api.dto.CriarEmpresaRequest;
import com.easyinventory.empresa.api.dto.CriarUsuarioEmpresaRequest;
import com.easyinventory.empresa.api.dto.EmpresaResponse;
import com.easyinventory.empresa.api.dto.UsuarioEmpresaResponse;
import com.easyinventory.empresa.application.usecase.CriarEmpresaUseCase;
import com.easyinventory.empresa.application.usecase.CriarUsuarioEmpresaUseCase;
import com.easyinventory.empresa.application.usecase.ListarMinhasEmpresasUseCase;
import com.easyinventory.empresa.application.usecase.ListarUsuariosEmpresaUseCase;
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
@RequestMapping("/api/empresas")
public class EmpresaController {

    private final CriarEmpresaUseCase criarEmpresaUseCase;
    private final ListarMinhasEmpresasUseCase listarMinhasEmpresasUseCase;
    private final ListarUsuariosEmpresaUseCase listarUsuariosEmpresaUseCase;
    private final CriarUsuarioEmpresaUseCase criarUsuarioEmpresaUseCase;

    public EmpresaController(
            CriarEmpresaUseCase criarEmpresaUseCase,
            ListarMinhasEmpresasUseCase listarMinhasEmpresasUseCase,
            ListarUsuariosEmpresaUseCase listarUsuariosEmpresaUseCase,
            CriarUsuarioEmpresaUseCase criarUsuarioEmpresaUseCase
    ) {
        this.criarEmpresaUseCase = criarEmpresaUseCase;
        this.listarMinhasEmpresasUseCase = listarMinhasEmpresasUseCase;
        this.listarUsuariosEmpresaUseCase = listarUsuariosEmpresaUseCase;
        this.criarUsuarioEmpresaUseCase = criarUsuarioEmpresaUseCase;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<EmpresaResponse> criar(
            @Valid @RequestBody CriarEmpresaRequest request,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED).body(criarEmpresaUseCase.executar(request, usuarioId));
    }

    @GetMapping
    public ResponseEntity<List<EmpresaResponse>> listarMinhas(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarMinhasEmpresasUseCase.executar(usuarioId));
    }

    @GetMapping("/{empresaId}/usuarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<List<UsuarioEmpresaResponse>> listarUsuarios(
            @PathVariable UUID empresaId,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarUsuariosEmpresaUseCase.executar(empresaId, usuarioId));
    }

    @PostMapping("/{empresaId}/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioEmpresaResponse> criarUsuario(
            @PathVariable UUID empresaId,
            @Valid @RequestBody CriarUsuarioEmpresaRequest request,
            Authentication authentication
    ) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(criarUsuarioEmpresaUseCase.executar(empresaId, request, solicitanteId));
    }
}

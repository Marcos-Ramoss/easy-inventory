package com.easyinventory.cliente.api.controller;

import com.easyinventory.cliente.api.dto.ClienteResponse;
import com.easyinventory.cliente.api.dto.CriarClienteRequest;
import com.easyinventory.cliente.api.dto.CriarUsuarioClienteRequest;
import com.easyinventory.cliente.api.dto.UsuarioClienteResponse;
import com.easyinventory.cliente.application.mapper.ClienteMapper;
import com.easyinventory.cliente.application.usecase.CriarClienteUseCase;
import com.easyinventory.cliente.application.usecase.CriarUsuarioClienteUseCase;
import com.easyinventory.cliente.application.usecase.ListarClientesUseCase;
import com.easyinventory.cliente.application.usecase.ListarUsuariosClienteUseCase;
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
@RequestMapping("/api/clientes")
public class ClienteController {

    private final CriarClienteUseCase criarClienteUseCase;
    private final ListarClientesUseCase listarClientesUseCase;
    private final ListarUsuariosClienteUseCase listarUsuariosClienteUseCase;
    private final CriarUsuarioClienteUseCase criarUsuarioClienteUseCase;
    private final ClienteMapper clienteMapper;

    public ClienteController(
            CriarClienteUseCase criarClienteUseCase,
            ListarClientesUseCase listarClientesUseCase,
            ListarUsuariosClienteUseCase listarUsuariosClienteUseCase,
            CriarUsuarioClienteUseCase criarUsuarioClienteUseCase,
            ClienteMapper clienteMapper
    ) {
        this.criarClienteUseCase = criarClienteUseCase;
        this.listarClientesUseCase = listarClientesUseCase;
        this.listarUsuariosClienteUseCase = listarUsuariosClienteUseCase;
        this.criarUsuarioClienteUseCase = criarUsuarioClienteUseCase;
        this.clienteMapper = clienteMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClienteResponse> criar(@Valid @RequestBody CriarClienteRequest request) {
        var cliente = criarClienteUseCase.executar(clienteMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteMapper.toResponse(cliente));
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listar(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        List<ClienteResponse> responses = listarClientesUseCase.executar(usuarioId).stream()
                .map(clienteMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{clienteId}/usuarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<List<UsuarioClienteResponse>> listarUsuarios(
            @PathVariable UUID clienteId,
            Authentication authentication
    ) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        List<UsuarioClienteResponse> responses = listarUsuariosClienteUseCase.executar(clienteId, solicitanteId).stream()
                .map(clienteMapper::toUsuarioResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/{clienteId}/usuarios")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<UsuarioClienteResponse> criarUsuario(
            @PathVariable UUID clienteId,
            @Valid @RequestBody CriarUsuarioClienteRequest request,
            Authentication authentication
    ) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        var usuario = criarUsuarioClienteUseCase.executar(
                clienteMapper.toCommand(clienteId, request, solicitanteId));
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clienteMapper.toUsuarioResponse(usuario));
    }
}

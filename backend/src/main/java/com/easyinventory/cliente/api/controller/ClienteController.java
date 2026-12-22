package com.easyinventory.cliente.api.controller;

import com.easyinventory.cliente.api.dto.AtualizarClienteRequest;
import com.easyinventory.cliente.api.dto.AtualizarUsuarioClienteRequest;
import com.easyinventory.cliente.api.dto.ClienteResponse;
import com.easyinventory.cliente.api.dto.CriarClienteRequest;
import com.easyinventory.cliente.api.dto.CriarUsuarioClienteRequest;
import com.easyinventory.cliente.api.dto.UsuarioClienteResponse;
import com.easyinventory.cliente.application.mapper.ClienteMapper;
import com.easyinventory.cliente.application.usecase.AtualizarClienteUseCase;
import com.easyinventory.cliente.application.usecase.AtualizarUsuarioClienteUseCase;
import com.easyinventory.cliente.application.usecase.CriarClienteUseCase;
import com.easyinventory.cliente.application.usecase.CriarUsuarioClienteUseCase;
import com.easyinventory.cliente.application.usecase.ExcluirClienteUseCase;
import com.easyinventory.cliente.application.usecase.ListarClientesUseCase;
import com.easyinventory.cliente.application.usecase.ListarUsuariosClienteUseCase;
import com.easyinventory.common.api.dto.PaginaResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final CriarClienteUseCase criarClienteUseCase;
    private final AtualizarClienteUseCase atualizarClienteUseCase;
    private final ExcluirClienteUseCase excluirClienteUseCase;
    private final ListarClientesUseCase listarClientesUseCase;
    private final ListarUsuariosClienteUseCase listarUsuariosClienteUseCase;
    private final CriarUsuarioClienteUseCase criarUsuarioClienteUseCase;
    private final AtualizarUsuarioClienteUseCase atualizarUsuarioClienteUseCase;
    private final ClienteMapper clienteMapper;

    public ClienteController(
            CriarClienteUseCase criarClienteUseCase,
            AtualizarClienteUseCase atualizarClienteUseCase,
            ExcluirClienteUseCase excluirClienteUseCase,
            ListarClientesUseCase listarClientesUseCase,
            ListarUsuariosClienteUseCase listarUsuariosClienteUseCase,
            CriarUsuarioClienteUseCase criarUsuarioClienteUseCase,
            AtualizarUsuarioClienteUseCase atualizarUsuarioClienteUseCase,
            ClienteMapper clienteMapper
    ) {
        this.criarClienteUseCase = criarClienteUseCase;
        this.atualizarClienteUseCase = atualizarClienteUseCase;
        this.excluirClienteUseCase = excluirClienteUseCase;
        this.listarClientesUseCase = listarClientesUseCase;
        this.listarUsuariosClienteUseCase = listarUsuariosClienteUseCase;
        this.criarUsuarioClienteUseCase = criarUsuarioClienteUseCase;
        this.atualizarUsuarioClienteUseCase = atualizarUsuarioClienteUseCase;
        this.clienteMapper = clienteMapper;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClienteResponse> criar(@Valid @RequestBody CriarClienteRequest request) {
        var cliente = criarClienteUseCase.executar(clienteMapper.toCommand(request));
        return ResponseEntity.status(HttpStatus.CREATED).body(clienteMapper.toResponse(cliente));
    }

    @GetMapping
    public ResponseEntity<List<ClienteResponse>> listar(
            @RequestParam(required = false) String busca,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        List<ClienteResponse> responses = listarClientesUseCase.executar(usuarioId, busca).stream()
                .map(clienteMapper::toResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/paginado")
    public ResponseEntity<PaginaResponse<ClienteResponse>> listarPaginado(
            @RequestParam(required = false) String busca,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        var pagina = listarClientesUseCase.executarPaginado(usuarioId, busca, page, size);
        return ResponseEntity.ok(PaginaResponse.from(pagina, clienteMapper::toResponse));
    }

    @PutMapping("/{clienteId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ClienteResponse> atualizar(
            @PathVariable UUID clienteId,
            @Valid @RequestBody AtualizarClienteRequest request
    ) {
        var cliente = atualizarClienteUseCase.executar(clienteMapper.toCommand(clienteId, request));
        return ResponseEntity.ok(clienteMapper.toResponse(cliente));
    }

    @DeleteMapping("/{clienteId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> excluir(@PathVariable UUID clienteId) {
        excluirClienteUseCase.executar(clienteId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{clienteId}/usuarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<List<UsuarioClienteResponse>> listarUsuarios(
            @PathVariable UUID clienteId,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String status,
            Authentication authentication
    ) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        List<UsuarioClienteResponse> responses = listarUsuariosClienteUseCase
                .executar(clienteId, solicitanteId, busca, status)
                .stream()
                .map(clienteMapper::toUsuarioResponse)
                .toList();
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{clienteId}/usuarios/paginado")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<PaginaResponse<UsuarioClienteResponse>> listarUsuariosPaginado(
            @PathVariable UUID clienteId,
            @RequestParam(required = false) String busca,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication
    ) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        var pagina = listarUsuariosClienteUseCase.executarPaginado(clienteId, solicitanteId, busca, status, page, size);
        return ResponseEntity.ok(PaginaResponse.from(pagina, clienteMapper::toUsuarioResponse));
    }

    @PostMapping("/{clienteId}/usuarios")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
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

    @PutMapping("/{clienteId}/usuarios/{usuarioId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
    public ResponseEntity<UsuarioClienteResponse> atualizarUsuario(
            @PathVariable UUID clienteId,
            @PathVariable UUID usuarioId,
            @Valid @RequestBody AtualizarUsuarioClienteRequest request,
            Authentication authentication
    ) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        var usuario = atualizarUsuarioClienteUseCase.executar(
                clienteMapper.toCommand(clienteId, usuarioId, request, solicitanteId));
        return ResponseEntity.ok(clienteMapper.toUsuarioResponse(usuario));
    }
}

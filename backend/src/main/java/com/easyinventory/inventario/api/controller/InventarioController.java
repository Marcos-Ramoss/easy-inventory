package com.easyinventory.inventario.api.controller;

import com.easyinventory.common.api.dto.PaginaResponse;
import com.easyinventory.inventario.api.dto.CriarInventarioRequest;
import com.easyinventory.inventario.api.dto.DivergenciaItemResponse;
import com.easyinventory.inventario.api.dto.DivergenciasPaginadasResponse;
import com.easyinventory.inventario.api.dto.HistoricoMovimentoItemResponse;
import com.easyinventory.inventario.api.dto.InventarioDetalheResponse;
import com.easyinventory.inventario.api.dto.InventarioItemResponse;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.api.dto.ResolverExcecaoRequest;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.application.usecase.CriarInventarioUseCase;
import com.easyinventory.inventario.application.usecase.DetalharInventarioUseCase;
import com.easyinventory.inventario.application.usecase.FinalizarInventarioUseCase;
import com.easyinventory.inventario.application.usecase.LiberarInventarioUseCase;
import com.easyinventory.inventario.application.usecase.ListarDivergenciasUseCase;
import com.easyinventory.inventario.application.usecase.ListarHistoricoItemUseCase;
import com.easyinventory.inventario.application.usecase.ListarInventariosUseCase;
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
        private final LiberarInventarioUseCase liberarInventarioUseCase;
        private final ListarDivergenciasUseCase listarDivergenciasUseCase;
        private final ListarHistoricoItemUseCase listarHistoricoItemUseCase;
        private final ResolverExcecaoItemUseCase resolverExcecaoItemUseCase;
        private final FinalizarInventarioUseCase finalizarInventarioUseCase;
        private final InventarioMapper inventarioMapper;

        public InventarioController(
                        CriarInventarioUseCase criarInventarioUseCase,
                        ListarInventariosUseCase listarInventariosUseCase,
                        DetalharInventarioUseCase detalharInventarioUseCase,
                        LiberarInventarioUseCase liberarInventarioUseCase,
                        ListarDivergenciasUseCase listarDivergenciasUseCase,
                        ListarHistoricoItemUseCase listarHistoricoItemUseCase,
                        ResolverExcecaoItemUseCase resolverExcecaoItemUseCase,
                        FinalizarInventarioUseCase finalizarInventarioUseCase,
                        InventarioMapper inventarioMapper) {
                this.criarInventarioUseCase = criarInventarioUseCase;
                this.listarInventariosUseCase = listarInventariosUseCase;
                this.detalharInventarioUseCase = detalharInventarioUseCase;
                this.liberarInventarioUseCase = liberarInventarioUseCase;
                this.listarDivergenciasUseCase = listarDivergenciasUseCase;
                this.listarHistoricoItemUseCase = listarHistoricoItemUseCase;
                this.resolverExcecaoItemUseCase = resolverExcecaoItemUseCase;
                this.finalizarInventarioUseCase = finalizarInventarioUseCase;
                this.inventarioMapper = inventarioMapper;
        }

        @PostMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<InventarioResponse> criar(
                        @Valid @RequestBody CriarInventarioRequest request,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = criarInventarioUseCase.executar(inventarioMapper.toCommand(request, usuarioId));
                return ResponseEntity.status(HttpStatus.CREATED).body(inventarioMapper.toResponse(resultado));
        }

        @GetMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<List<InventarioResponse>> listar(
                        @RequestParam UUID clienteId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                List<InventarioResponse> responses = listarInventariosUseCase.executar(clienteId, usuarioId).stream()
                                .map(inventarioMapper::toResponse)
                                .toList();
                return ResponseEntity.ok(responses);
        }

        @GetMapping("/{id}")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<InventarioDetalheResponse> detalhar(
                        @PathVariable UUID id,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = detalharInventarioUseCase.executar(id, usuarioId);
                return ResponseEntity.ok(inventarioMapper.toDetalheResponse(resultado));
        }

        @PostMapping("/{id}/liberar")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<InventarioResponse> liberar(
                        @PathVariable UUID id,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = liberarInventarioUseCase.executar(id, usuarioId);
                return ResponseEntity.ok(inventarioMapper.toResponse(resultado));
        }

        @GetMapping("/{id}/divergencias")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<List<DivergenciaItemResponse>> divergencias(
                        @PathVariable UUID id,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                List<DivergenciaItemResponse> responses = listarDivergenciasUseCase.executar(id, usuarioId).stream()
                                .map(inventarioMapper::toDivergenciaResponse)
                                .toList();
                return ResponseEntity.ok(responses);
        }

        @GetMapping("/paginado")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<PaginaResponse<InventarioResponse>> listarPaginado(
                        @RequestParam UUID clienteId,
                        @RequestParam(required = false) String busca,
                        @RequestParam(required = false) String status,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "10") int size,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var pagina = listarInventariosUseCase.executarPaginado(clienteId, usuarioId, busca, status, page, size);
                return ResponseEntity.ok(PaginaResponse.from(pagina, inventarioMapper::toResponse));
        }

        @GetMapping("/{id}/divergencias/paginado")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<DivergenciasPaginadasResponse> divergenciasPaginado(
                        @PathVariable UUID id,
                        @RequestParam(required = false) String busca,
                        @RequestParam(required = false) String operador,
                        @RequestParam(defaultValue = "false") boolean somenteDivergencias,
                        @RequestParam(defaultValue = "0") int page,
                        @RequestParam(defaultValue = "15") int size,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = listarDivergenciasUseCase.executarPaginado(
                                id, usuarioId, busca, operador, somenteDivergencias, page, size);
                return ResponseEntity.ok(inventarioMapper.toDivergenciasPaginadasResponse(resultado));
        }

        @GetMapping("/{inventarioId}/itens/{itemId}/historico")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<List<HistoricoMovimentoItemResponse>> historicoItem(
                        @PathVariable UUID inventarioId,
                        @PathVariable UUID itemId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                List<HistoricoMovimentoItemResponse> responses = listarHistoricoItemUseCase
                                .executar(inventarioId, itemId, usuarioId)
                                .stream()
                                .map(inventarioMapper::toHistoricoResponse)
                                .toList();
                return ResponseEntity.ok(responses);
        }

        @PostMapping("/{id}/itens/{itemId}/resolver-excecao")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<InventarioItemResponse> resolverExcecao(
                        @PathVariable UUID id,
                        @PathVariable UUID itemId,
                        @Valid @RequestBody ResolverExcecaoRequest request,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var item = resolverExcecaoItemUseCase.executar(
                                inventarioMapper.toCommand(id, itemId, request, usuarioId));
                return ResponseEntity.ok(inventarioMapper.toItemResponse(item));
        }

        @PostMapping("/{id}/finalizar")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<InventarioResponse> finalizar(
                        @PathVariable UUID id,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = finalizarInventarioUseCase.executar(id, usuarioId);
                return ResponseEntity.ok(inventarioMapper.toResponse(resultado));
        }
}

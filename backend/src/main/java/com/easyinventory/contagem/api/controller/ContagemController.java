package com.easyinventory.contagem.api.controller;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.AtribuirContagemRequest;
import com.easyinventory.contagem.api.dto.AtribuirMultiplosOperadoresRequest;
import com.easyinventory.contagem.api.dto.ContagemEtapaResumoResponse;
import com.easyinventory.contagem.api.dto.FinalizarContagemResponse;
import com.easyinventory.contagem.api.dto.ItemContagemCegaResponse;
import com.easyinventory.contagem.api.dto.MinhaContagemResponse;
import com.easyinventory.contagem.api.dto.MovimentoContagemResponse;
import com.easyinventory.contagem.api.dto.RegistrarMovimentoRequest;
import com.easyinventory.contagem.application.usecase.AtribuirContagemUseCase;
import com.easyinventory.contagem.application.usecase.AtribuirMultiplosOperadoresUseCase;
import com.easyinventory.contagem.application.usecase.FinalizarContagemUseCase;
import com.easyinventory.contagem.application.usecase.ListarContagensDoInventarioUseCase;
import com.easyinventory.contagem.application.usecase.ListarItensContagemCegaUseCase;
import com.easyinventory.contagem.application.usecase.ListarMinhasContagensUseCase;
import com.easyinventory.contagem.application.usecase.RegistrarMovimentoContagemUseCase;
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
@RequestMapping("/api/contagens")
public class ContagemController {

    private final ListarContagensDoInventarioUseCase listarContagensDoInventarioUseCase;
    private final AtribuirContagemUseCase atribuirContagemUseCase;
    private final AtribuirMultiplosOperadoresUseCase atribuirMultiplosOperadoresUseCase;
    private final ListarMinhasContagensUseCase listarMinhasContagensUseCase;
    private final ListarItensContagemCegaUseCase listarItensContagemCegaUseCase;
    private final RegistrarMovimentoContagemUseCase registrarMovimentoContagemUseCase;
    private final FinalizarContagemUseCase finalizarContagemUseCase;

    public ContagemController(
            ListarContagensDoInventarioUseCase listarContagensDoInventarioUseCase,
            AtribuirContagemUseCase atribuirContagemUseCase,
            AtribuirMultiplosOperadoresUseCase atribuirMultiplosOperadoresUseCase,
            ListarMinhasContagensUseCase listarMinhasContagensUseCase,
            ListarItensContagemCegaUseCase listarItensContagemCegaUseCase,
            RegistrarMovimentoContagemUseCase registrarMovimentoContagemUseCase,
            FinalizarContagemUseCase finalizarContagemUseCase
    ) {
        this.listarContagensDoInventarioUseCase = listarContagensDoInventarioUseCase;
        this.atribuirContagemUseCase = atribuirContagemUseCase;
        this.atribuirMultiplosOperadoresUseCase = atribuirMultiplosOperadoresUseCase;
        this.listarMinhasContagensUseCase = listarMinhasContagensUseCase;
        this.listarItensContagemCegaUseCase = listarItensContagemCegaUseCase;
        this.registrarMovimentoContagemUseCase = registrarMovimentoContagemUseCase;
        this.finalizarContagemUseCase = finalizarContagemUseCase;
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<List<ContagemEtapaResumoResponse>> listarPorInventario(
            @RequestParam UUID inventarioId,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarContagensDoInventarioUseCase.executar(inventarioId, usuarioId));
    }

    @PostMapping("/{contagemId}/atribuicoes")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<AtribuicaoResponse> atribuir(
            @PathVariable UUID contagemId,
            @Valid @RequestBody AtribuirContagemRequest request,
            Authentication authentication) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(atribuirContagemUseCase.executar(contagemId, request, solicitanteId));
    }

    @PostMapping("/{contagemId}/atribuicoes/lote")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<List<AtribuicaoResponse>> atribuirEmLote(
            @PathVariable UUID contagemId,
            @Valid @RequestBody AtribuirMultiplosOperadoresRequest request,
            Authentication authentication) {
        UUID solicitanteId = (UUID) authentication.getPrincipal();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(atribuirMultiplosOperadoresUseCase.executar(contagemId, request, solicitanteId));
    }

    @GetMapping("/minhas")
    public ResponseEntity<List<MinhaContagemResponse>> minhas(Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarMinhasContagensUseCase.executar(usuarioId));
    }

    @GetMapping("/{contagemId}/itens")
    public ResponseEntity<List<ItemContagemCegaResponse>> listarItensCegos(
            @PathVariable UUID contagemId,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(listarItensContagemCegaUseCase.executar(contagemId, usuarioId));
    }

    @PostMapping("/{contagemId}/movimentos")
    public ResponseEntity<MovimentoContagemResponse> registrarMovimento(
            @PathVariable UUID contagemId,
            @Valid @RequestBody RegistrarMovimentoRequest request,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(registrarMovimentoContagemUseCase.executar(contagemId, request, usuarioId));
    }

    @PostMapping("/{contagemId}/finalizar")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPERVISOR')")
    public ResponseEntity<FinalizarContagemResponse> finalizar(
            @PathVariable UUID contagemId,
            Authentication authentication) {
        UUID usuarioId = (UUID) authentication.getPrincipal();
        return ResponseEntity.ok(finalizarContagemUseCase.executar(contagemId, usuarioId));
    }
}

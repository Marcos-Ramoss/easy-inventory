package com.easyinventory.contagem.api.controller;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.AtribuirMultiplosOperadoresRequest;
import com.easyinventory.contagem.api.dto.ContagemEtapaResumoResponse;
import com.easyinventory.contagem.api.dto.FinalizarContagemResponse;
import com.easyinventory.contagem.api.dto.ItemContagemCegaResponse;
import com.easyinventory.contagem.api.dto.MinhaContagemResponse;
import com.easyinventory.contagem.api.dto.MovimentoContagemResponse;
import com.easyinventory.contagem.api.dto.RegistrarMovimentoRequest;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.usecase.AtribuirMultiplosOperadoresUseCase;
import com.easyinventory.contagem.application.usecase.FinalizarContagemOperadorUseCase;
import com.easyinventory.contagem.application.usecase.FinalizarContagemUseCase;
import com.easyinventory.contagem.application.usecase.ListarContagensDoInventarioUseCase;
import com.easyinventory.contagem.application.usecase.ListarItensContagemCegaUseCase;
import com.easyinventory.contagem.application.usecase.ListarMinhasContagensUseCase;
import com.easyinventory.contagem.application.usecase.PegarItemContagemUseCase;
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
        private final AtribuirMultiplosOperadoresUseCase atribuirMultiplosOperadoresUseCase;
        private final ListarMinhasContagensUseCase listarMinhasContagensUseCase;
        private final ListarItensContagemCegaUseCase listarItensContagemCegaUseCase;
        private final PegarItemContagemUseCase pegarItemContagemUseCase;
        private final RegistrarMovimentoContagemUseCase registrarMovimentoContagemUseCase;
        private final FinalizarContagemOperadorUseCase finalizarContagemOperadorUseCase;
        private final FinalizarContagemUseCase finalizarContagemUseCase;
        private final ContagemMapper contagemMapper;

        public ContagemController(
                        ListarContagensDoInventarioUseCase listarContagensDoInventarioUseCase,
                        AtribuirMultiplosOperadoresUseCase atribuirMultiplosOperadoresUseCase,
                        ListarMinhasContagensUseCase listarMinhasContagensUseCase,
                        ListarItensContagemCegaUseCase listarItensContagemCegaUseCase,
                        PegarItemContagemUseCase pegarItemContagemUseCase,
                        RegistrarMovimentoContagemUseCase registrarMovimentoContagemUseCase,
                        FinalizarContagemOperadorUseCase finalizarContagemOperadorUseCase,
                        FinalizarContagemUseCase finalizarContagemUseCase,
                        ContagemMapper contagemMapper) {
                this.listarContagensDoInventarioUseCase = listarContagensDoInventarioUseCase;
                this.atribuirMultiplosOperadoresUseCase = atribuirMultiplosOperadoresUseCase;
                this.listarMinhasContagensUseCase = listarMinhasContagensUseCase;
                this.listarItensContagemCegaUseCase = listarItensContagemCegaUseCase;
                this.pegarItemContagemUseCase = pegarItemContagemUseCase;
                this.registrarMovimentoContagemUseCase = registrarMovimentoContagemUseCase;
                this.finalizarContagemOperadorUseCase = finalizarContagemOperadorUseCase;
                this.finalizarContagemUseCase = finalizarContagemUseCase;
                this.contagemMapper = contagemMapper;
        }

        @GetMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<List<ContagemEtapaResumoResponse>> listarPorInventario(
                        @RequestParam UUID inventarioId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                List<ContagemEtapaResumoResponse> responses = listarContagensDoInventarioUseCase
                                .executar(inventarioId, usuarioId).stream()
                                .map(contagemMapper::toEtapaResumoResponse)
                                .toList();
                return ResponseEntity.ok(responses);
        }

        @PostMapping("/{rodadaId}/atribuicoes/lote")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<List<AtribuicaoResponse>> atribuirEmLote(
                        @PathVariable UUID rodadaId,
                        @Valid @RequestBody AtribuirMultiplosOperadoresRequest request,
                        Authentication authentication) {
                UUID solicitanteId = (UUID) authentication.getPrincipal();
                var command = contagemMapper.toCommand(rodadaId, request, solicitanteId);
                List<AtribuicaoResponse> responses = atribuirMultiplosOperadoresUseCase.executar(command).stream()
                                .map(contagemMapper::toAtribuicaoResponse)
                                .toList();
                return ResponseEntity.status(HttpStatus.CREATED).body(responses);
        }

        @GetMapping("/minhas")
        public ResponseEntity<List<MinhaContagemResponse>> minhas(Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                List<MinhaContagemResponse> responses = listarMinhasContagensUseCase.executar(usuarioId).stream()
                                .map(contagemMapper::toMinhaContagemResponse)
                                .toList();
                return ResponseEntity.ok(responses);
        }

        @GetMapping("/{rodadaId}/itens")
        public ResponseEntity<List<ItemContagemCegaResponse>> listarItensCegos(
                        @PathVariable UUID rodadaId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                List<ItemContagemCegaResponse> responses = listarItensContagemCegaUseCase
                                .executar(rodadaId, usuarioId).stream()
                                .map(contagemMapper::toItemCegoResponse)
                                .toList();
                return ResponseEntity.ok(responses);
        }

        @PostMapping("/{rodadaId}/itens/{contagemId}/pegar")
        public ResponseEntity<ItemContagemCegaResponse> pegarItem(
                        @PathVariable UUID rodadaId,
                        @PathVariable UUID contagemId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = pegarItemContagemUseCase.executar(rodadaId, contagemId, usuarioId);
                return ResponseEntity.ok(contagemMapper.toItemCegoResponse(resultado));
        }

        @PostMapping("/{rodadaId}/movimentos")
        public ResponseEntity<MovimentoContagemResponse> registrarMovimento(
                        @PathVariable UUID rodadaId,
                        @Valid @RequestBody RegistrarMovimentoRequest request,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var command = contagemMapper.toCommand(rodadaId, request, usuarioId);
                var resultado = registrarMovimentoContagemUseCase.executar(command);
                return ResponseEntity.ok(contagemMapper.toMovimentoResponse(resultado));
        }

        @PostMapping("/{rodadaId}/finalizar-operador")
        public ResponseEntity<MinhaContagemResponse> finalizarOperador(
                        @PathVariable UUID rodadaId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = finalizarContagemOperadorUseCase.executar(rodadaId, usuarioId);
                return ResponseEntity.ok(contagemMapper.toMinhaContagemResponse(resultado));
        }

        @PostMapping("/{rodadaId}/finalizar")
        @PreAuthorize("hasAnyRole('ADMIN', 'GERENTE')")
        public ResponseEntity<FinalizarContagemResponse> finalizarRodada(
                        @PathVariable UUID rodadaId,
                        Authentication authentication) {
                UUID usuarioId = (UUID) authentication.getPrincipal();
                var resultado = finalizarContagemUseCase.executar(rodadaId, usuarioId);
                return ResponseEntity.ok(contagemMapper.toFinalizarContagemResponse(resultado));
        }
}

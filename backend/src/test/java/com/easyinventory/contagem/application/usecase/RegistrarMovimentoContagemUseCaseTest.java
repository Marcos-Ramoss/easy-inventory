package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.command.RegistrarMovimentoCommand;
import com.easyinventory.contagem.application.result.MovimentoContagemResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemOperador;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemMovimentoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarMovimentoContagemUseCaseTest {

    @Mock
    private ValidatorContagem validatorContagem;

    @Mock
    private ContagemRepository contagemRepository;

    @Mock
    private ContagemMovimentoRepository contagemMovimentoRepository;

    private RegistrarMovimentoContagemUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarMovimentoContagemUseCase(
                validatorContagem,
                contagemRepository,
                contagemMovimentoRepository
        );
    }

    @Test
    void deveRegistrarIncrementoEAtualizarQuantidade() {
        UUID rodadaId = UUID.randomUUID();
        UUID contagemId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        UUID eventoId = UUID.randomUUID();

        ContagemRodada rodada = new ContagemRodada(rodadaId, UUID.randomUUID(), (short) 1, false, OffsetDateTime.now(), null, null);
        ContagemOperador operador = new ContagemOperador(UUID.randomUUID(), rodadaId, usuarioId, false, null);
        Contagem linha = new Contagem(contagemId, UUID.randomUUID(), UUID.randomUUID(), rodadaId, (short) 1, usuarioId, StatusContagemLinha.PENDENTE);

        when(validatorContagem.validarRodadaAberta(rodadaId)).thenReturn(rodada);
        when(validatorContagem.validarOperadorNaRodada(rodadaId, usuarioId)).thenReturn(operador);
        when(validatorContagem.validarItemDoOperador(rodadaId, contagemId, usuarioId)).thenReturn(linha);
        when(validatorContagem.calcularNovaQuantidade(null, TipoMovimentoContagem.INCREMENTO, 1)).thenReturn(1);
        when(contagemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegistrarMovimentoCommand command = new RegistrarMovimentoCommand(
                rodadaId, contagemId, TipoMovimentoContagem.INCREMENTO, 1, eventoId, null, usuarioId
        );
        MovimentoContagemResult result = useCase.executar(command);

        assertFalse(result.isIdempotenteRepetido());
        assertEquals(1, result.getContagem().getQuantidade());
        assertEquals(StatusContagemLinha.CONTADO, result.getContagem().getStatus());
        verify(contagemMovimentoRepository).save(any());
    }

    @Test
    void deveRetornarSemAlterarQuandoEventoClienteIdForRepetido() {
        UUID rodadaId = UUID.randomUUID();
        UUID contagemId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        UUID eventoId = UUID.randomUUID();

        ContagemRodada rodada = new ContagemRodada(rodadaId, UUID.randomUUID(), (short) 1, false, OffsetDateTime.now(), null, null);
        ContagemOperador operador = new ContagemOperador(UUID.randomUUID(), rodadaId, usuarioId, false, null);
        Contagem linha = new Contagem(contagemId, UUID.randomUUID(), UUID.randomUUID(), rodadaId, (short) 1, usuarioId, StatusContagemLinha.PENDENTE);
        linha.registrarQuantidade(1, eventoId, null, OffsetDateTime.now());

        when(validatorContagem.validarRodadaAberta(rodadaId)).thenReturn(rodada);
        when(validatorContagem.validarOperadorNaRodada(rodadaId, usuarioId)).thenReturn(operador);
        when(validatorContagem.validarItemDoOperador(rodadaId, contagemId, usuarioId)).thenReturn(linha);

        RegistrarMovimentoCommand command = new RegistrarMovimentoCommand(
                rodadaId, contagemId, TipoMovimentoContagem.INCREMENTO, 1, eventoId, null, usuarioId
        );
        MovimentoContagemResult result = useCase.executar(command);

        assertTrue(result.isIdempotenteRepetido());
        assertEquals(1, result.getContagem().getQuantidade());
        verify(contagemRepository, never()).save(any());
    }
}

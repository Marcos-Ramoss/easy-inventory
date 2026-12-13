package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.MovimentoContagemResponse;
import com.easyinventory.contagem.api.dto.RegistrarMovimentoRequest;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Atribuicao;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.ContagemMovimento;
import com.easyinventory.contagem.domain.model.OrigemMovimentoContagem;
import com.easyinventory.contagem.domain.model.StatusContagem;
import com.easyinventory.contagem.domain.model.StatusContagemItem;
import com.easyinventory.contagem.domain.model.TipoMovimentoContagem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemMovimentoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.Optional;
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
    private ContagemItemRepository contagemItemRepository;

    @Mock
    private ContagemMovimentoRepository contagemMovimentoRepository;

    private RegistrarMovimentoContagemUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarMovimentoContagemUseCase(
                validatorContagem,
                contagemRepository,
                contagemItemRepository,
                contagemMovimentoRepository,
                new ContagemMapper()
        );
    }

    @Test
    void deveRegistrarIncrementoEAtualizarQuantidade() {
        UUID contagemId = UUID.randomUUID();
        UUID atribuicaoId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        UUID eventoId = UUID.randomUUID();

        Contagem contagem = new Contagem(contagemId, UUID.randomUUID(), (short) 1, StatusContagem.ABERTA, OffsetDateTime.now());
        Atribuicao atribuicao = new Atribuicao(atribuicaoId, contagemId, usuarioId, null, "ATIVA");
        ContagemItem item = new ContagemItem(itemId, contagemId, UUID.randomUUID(), atribuicaoId, StatusContagemItem.PENDENTE);

        when(validatorContagem.validarContagemAberta(contagemId)).thenReturn(contagem);
        when(validatorContagem.validarAtribuicaoDoOperador(contagemId, usuarioId)).thenReturn(atribuicao);
        when(validatorContagem.validarItemDaAtribuicao(contagemId, itemId, atribuicaoId)).thenReturn(item);
        when(contagemMovimentoRepository.findByContagemItemIdAndEventoClienteId(itemId, eventoId))
                .thenReturn(Optional.empty());
        when(validatorContagem.calcularNovaQuantidade(null, TipoMovimentoContagem.INCREMENTO, 1)).thenReturn(1);
        when(contagemMovimentoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        RegistrarMovimentoRequest request = new RegistrarMovimentoRequest(
                eventoId, itemId, TipoMovimentoContagem.INCREMENTO, 1, OrigemMovimentoContagem.CAMERA, null
        );
        MovimentoContagemResponse response = useCase.executar(contagemId, request, usuarioId);

        assertFalse(response.isIdempotenteRepetido());
        assertEquals(1, response.getQuantidadeNova());
        assertEquals("CONTADO", response.getStatusItem());
        assertEquals(StatusContagem.EM_ANDAMENTO, contagem.getStatus());
    }

    @Test
    void deveRetornarMovimentoExistenteQuandoEventoClienteIdForRepetido() {
        UUID contagemId = UUID.randomUUID();
        UUID atribuicaoId = UUID.randomUUID();
        UUID itemId = UUID.randomUUID();
        UUID usuarioId = UUID.randomUUID();
        UUID eventoId = UUID.randomUUID();

        Contagem contagem = new Contagem(contagemId, UUID.randomUUID(), (short) 1, StatusContagem.EM_ANDAMENTO, OffsetDateTime.now());
        Atribuicao atribuicao = new Atribuicao(atribuicaoId, contagemId, usuarioId, null, "ATIVA");
        ContagemItem item = new ContagemItem(itemId, contagemId, UUID.randomUUID(), atribuicaoId, StatusContagemItem.CONTADO);
        ContagemMovimento existente = new ContagemMovimento(
                UUID.randomUUID(), itemId, eventoId, TipoMovimentoContagem.INCREMENTO,
                1, 0, 1, OrigemMovimentoContagem.CAMERA, null, usuarioId, OffsetDateTime.now(), OffsetDateTime.now()
        );

        when(validatorContagem.validarContagemAberta(contagemId)).thenReturn(contagem);
        when(validatorContagem.validarAtribuicaoDoOperador(contagemId, usuarioId)).thenReturn(atribuicao);
        when(validatorContagem.validarItemDaAtribuicao(contagemId, itemId, atribuicaoId)).thenReturn(item);
        when(contagemMovimentoRepository.findByContagemItemIdAndEventoClienteId(itemId, eventoId))
                .thenReturn(Optional.of(existente));

        RegistrarMovimentoRequest request = new RegistrarMovimentoRequest(
                eventoId, itemId, TipoMovimentoContagem.INCREMENTO, 1, OrigemMovimentoContagem.CAMERA, null
        );
        MovimentoContagemResponse response = useCase.executar(contagemId, request, usuarioId);

        assertTrue(response.isIdempotenteRepetido());
        assertEquals(1, response.getQuantidadeNova());
        verify(contagemMovimentoRepository, never()).save(any());
    }
}

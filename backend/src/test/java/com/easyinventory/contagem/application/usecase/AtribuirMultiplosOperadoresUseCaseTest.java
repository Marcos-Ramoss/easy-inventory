package com.easyinventory.contagem.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.contagem.application.command.AtribuirOperadoresCommand;
import com.easyinventory.contagem.application.result.AtribuicaoResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemOperadorRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AtribuirMultiplosOperadoresUseCaseTest {

    @Mock
    private ValidatorContagem validatorContagem;

    @Mock
    private ValidatorInventario validatorInventario;

    @Mock
    private ValidatorCliente validatorCliente;

    @Mock
    private ContagemOperadorRepository contagemOperadorRepository;

    @Mock
    private ContagemRepository contagemRepository;

    private AtribuirMultiplosOperadoresUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AtribuirMultiplosOperadoresUseCase(
                validatorContagem,
                validatorInventario,
                validatorCliente,
                contagemOperadorRepository,
                contagemRepository
        );
    }

    @Test
    void deveDividirItensEquilibradamenteEntreOperadoresSelecionados() {
        UUID rodadaId = UUID.randomUUID();
        UUID inventarioId = UUID.randomUUID();
        UUID clienteId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        UUID joaoId = UUID.randomUUID();
        UUID mariaId = UUID.randomUUID();

        ContagemRodada rodada = new ContagemRodada(rodadaId, inventarioId, (short) 1, false, OffsetDateTime.now(), null, null);
        Inventario inventario = new Inventario(
                inventarioId, clienteId, solicitanteId, "Inv", LocalDate.now(),
                StatusInventario.EM_CONTAGEM, OffsetDateTime.now()
        );
        List<Contagem> itens = List.of(
                novaLinha(rodadaId, inventarioId), novaLinha(rodadaId, inventarioId), novaLinha(rodadaId, inventarioId),
                novaLinha(rodadaId, inventarioId), novaLinha(rodadaId, inventarioId)
        );

        when(validatorContagem.validarRodadaAberta(rodadaId)).thenReturn(rodada);
        when(validatorInventario.validarAcessoInventario(inventarioId, solicitanteId)).thenReturn(inventario);
        when(contagemOperadorRepository.findByRodadaIdAndUsuarioId(any(), any())).thenReturn(Optional.empty());
        when(contagemOperadorRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(contagemRepository.findByRodadaId(rodadaId)).thenReturn(itens);

        List<AtribuicaoResult> respostas = useCase.executar(
                new AtribuirOperadoresCommand(rodadaId, List.of(joaoId, mariaId), solicitanteId)
        );

        assertEquals(2, respostas.size());
        assertEquals(3, respostas.get(0).getTotalItensAtribuidos());
        assertEquals(2, respostas.get(1).getTotalItensAtribuidos());
    }

    private Contagem novaLinha(UUID rodadaId, UUID inventarioId) {
        return new Contagem(UUID.randomUUID(), UUID.randomUUID(), inventarioId, rodadaId, (short) 1, null, StatusContagemLinha.PENDENTE);
    }
}

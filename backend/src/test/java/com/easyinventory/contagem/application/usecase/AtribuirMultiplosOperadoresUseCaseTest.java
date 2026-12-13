package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.AtribuicaoResponse;
import com.easyinventory.contagem.api.dto.AtribuirMultiplosOperadoresRequest;
import com.easyinventory.contagem.application.mapper.ContagemMapper;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.StatusContagem;
import com.easyinventory.contagem.domain.model.StatusContagemItem;
import com.easyinventory.contagem.infrastructure.repository.AtribuicaoRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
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
    private ValidatorEmpresa validatorEmpresa;

    @Mock
    private AtribuicaoRepository atribuicaoRepository;

    @Mock
    private ContagemItemRepository contagemItemRepository;

    private AtribuirMultiplosOperadoresUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new AtribuirMultiplosOperadoresUseCase(
                validatorContagem,
                validatorInventario,
                validatorEmpresa,
                atribuicaoRepository,
                contagemItemRepository,
                new ContagemMapper()
        );
    }

    @Test
    void deveDividirItensEquilibradamenteEntreOperadoresSelecionados() {
        UUID contagemId = UUID.randomUUID();
        UUID inventarioId = UUID.randomUUID();
        UUID empresaId = UUID.randomUUID();
        UUID solicitanteId = UUID.randomUUID();
        UUID joaoId = UUID.randomUUID();
        UUID mariaId = UUID.randomUUID();

        Contagem contagem = new Contagem(contagemId, inventarioId, (short) 1, StatusContagem.ABERTA, OffsetDateTime.now());
        Inventario inventario = new Inventario(
                inventarioId, empresaId, UUID.randomUUID(), "Inv", LocalDate.now(),
                StatusInventario.PUBLICADO, solicitanteId, OffsetDateTime.now()
        );
        List<ContagemItem> itens = List.of(
                novoItem(contagemId), novoItem(contagemId), novoItem(contagemId),
                novoItem(contagemId), novoItem(contagemId)
        );

        when(validatorContagem.validarContagemAberta(contagemId)).thenReturn(contagem);
        when(validatorInventario.validarAcessoInventario(inventarioId, solicitanteId)).thenReturn(inventario);
        when(atribuicaoRepository.findByContagemIdAndUsuarioId(any(), any())).thenReturn(Optional.empty());
        when(atribuicaoRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(contagemItemRepository.findByContagemId(contagemId)).thenReturn(itens);

        List<AtribuicaoResponse> respostas = useCase.executar(
                contagemId,
                new AtribuirMultiplosOperadoresRequest(List.of(joaoId, mariaId)),
                solicitanteId
        );

        assertEquals(2, respostas.size());
        assertEquals(3, respostas.get(0).getTotalItensAtribuidos());
        assertEquals(2, respostas.get(1).getTotalItensAtribuidos());
    }

    private ContagemItem novoItem(UUID contagemId) {
        return new ContagemItem(UUID.randomUUID(), contagemId, UUID.randomUUID(), null, StatusContagemItem.PENDENTE);
    }
}

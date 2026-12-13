package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.api.dto.FinalizarContagemResponse;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemItem;
import com.easyinventory.contagem.domain.model.StatusContagem;
import com.easyinventory.contagem.domain.model.StatusContagemItem;
import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinalizarContagemUseCaseTest {

    @Mock
    private ValidatorContagem validatorContagem;

    @Mock
    private ValidatorInventario validatorInventario;

    @Mock
    private ContagemRepository contagemRepository;

    @Mock
    private ContagemItemRepository contagemItemRepository;

    @Mock
    private InventarioItemRepository inventarioItemRepository;

    private FinalizarContagemUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new FinalizarContagemUseCase(
                validatorContagem,
                validatorInventario,
                contagemRepository,
                contagemItemRepository,
                inventarioItemRepository
        );
    }

    @Test
    void deveValidarConferenteEEnviarDivergenteParaEtapa2() {
        UUID invId = UUID.randomUUID();
        UUID c1Id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Contagem c1 = new Contagem(c1Id, invId, (short) 1, StatusContagem.EM_ANDAMENTO, OffsetDateTime.now());
        InventarioItem ok = new InventarioItem(UUID.randomUUID(), invId, UUID.randomUUID(), null, "Calça", 20, StatusInventarioItem.EM_CONTAGEM);
        InventarioItem div = new InventarioItem(UUID.randomUUID(), invId, UUID.randomUUID(), null, "Camiseta", 15, StatusInventarioItem.EM_CONTAGEM);

        ContagemItem ciOk = new ContagemItem(UUID.randomUUID(), c1Id, ok.getId(), UUID.randomUUID(), StatusContagemItem.CONTADO);
        ciOk.registrarContagem(20, userId, OffsetDateTime.now());
        ContagemItem ciDiv = new ContagemItem(UUID.randomUUID(), c1Id, div.getId(), UUID.randomUUID(), StatusContagemItem.CONTADO);
        ciDiv.registrarContagem(10, userId, OffsetDateTime.now());

        when(validatorContagem.validarContagemAberta(c1Id)).thenReturn(c1);
        when(contagemItemRepository.findByContagemId(c1Id)).thenReturn(List.of(ciOk, ciDiv));
        when(inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(invId)).thenReturn(List.of(ok, div));
        when(contagemRepository.findByInventarioIdOrderByNumeroEtapaAsc(invId)).thenReturn(List.of(c1));
        when(contagemRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FinalizarContagemResponse res = useCase.executar(c1Id, userId);

        assertEquals(1, res.getItensValidados());
        assertEquals(1, res.getItensEnviadosRecontagem());
        assertEquals((short) 2, res.getProximaEtapaCriada());
        assertEquals(StatusInventarioItem.VALIDADO, ok.getStatus());
        assertEquals(StatusInventarioItem.RECONTAGEM, div.getStatus());
    }

    @Test
    void deveEnviarParaAnaliseSupervisorQuandoTresContagensForemDistintas() {
        UUID invId = UUID.randomUUID();
        UUID c1Id = UUID.randomUUID();
        UUID c2Id = UUID.randomUUID();
        UUID c3Id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        Contagem c1 = new Contagem(c1Id, invId, (short) 1, StatusContagem.ENCERRADA, OffsetDateTime.now());
        Contagem c2 = new Contagem(c2Id, invId, (short) 2, StatusContagem.ENCERRADA, OffsetDateTime.now());
        Contagem c3 = new Contagem(c3Id, invId, (short) 3, StatusContagem.EM_ANDAMENTO, OffsetDateTime.now());
        InventarioItem item = new InventarioItem(UUID.randomUUID(), invId, UUID.randomUUID(), null, "Tênis", 30, StatusInventarioItem.RECONTAGEM);

        ContagemItem ci1 = new ContagemItem(UUID.randomUUID(), c1Id, item.getId(), UUID.randomUUID(), StatusContagemItem.CONTADO);
        ci1.registrarContagem(28, userId, OffsetDateTime.now());
        ContagemItem ci2 = new ContagemItem(UUID.randomUUID(), c2Id, item.getId(), UUID.randomUUID(), StatusContagemItem.CONTADO);
        ci2.registrarContagem(29, userId, OffsetDateTime.now());
        ContagemItem ci3 = new ContagemItem(UUID.randomUUID(), c3Id, item.getId(), UUID.randomUUID(), StatusContagemItem.CONTADO);
        ci3.registrarContagem(27, userId, OffsetDateTime.now());

        when(validatorContagem.validarContagemAberta(c3Id)).thenReturn(c3);
        when(contagemItemRepository.findByContagemId(c1Id)).thenReturn(List.of(ci1));
        when(contagemItemRepository.findByContagemId(c2Id)).thenReturn(List.of(ci2));
        when(contagemItemRepository.findByContagemId(c3Id)).thenReturn(List.of(ci3));
        when(inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(invId)).thenReturn(List.of(item));
        when(contagemRepository.findByInventarioIdOrderByNumeroEtapaAsc(invId)).thenReturn(List.of(c1, c2, c3));
        when(contagemRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FinalizarContagemResponse res = useCase.executar(c3Id, userId);

        assertEquals(0, res.getItensValidados());
        assertEquals(1, res.getItensAnaliseSupervisor());
        assertEquals(StatusInventarioItem.ANALISE_SUPERVISOR, item.getStatus());
    }
}

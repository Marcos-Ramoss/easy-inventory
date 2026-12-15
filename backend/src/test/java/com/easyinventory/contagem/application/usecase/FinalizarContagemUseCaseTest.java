package com.easyinventory.contagem.application.usecase;

import com.easyinventory.contagem.application.result.FinalizarContagemResult;
import com.easyinventory.contagem.application.validator.ValidatorContagem;
import com.easyinventory.contagem.domain.model.Contagem;
import com.easyinventory.contagem.domain.model.ContagemRodada;
import com.easyinventory.contagem.domain.model.StatusContagemLinha;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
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
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FinalizarContagemUseCaseTest {

    @Mock
    private ValidatorContagem validatorContagem;

    @Mock
    private ValidatorInventario validatorInventario;

    @Mock
    private ContagemRodadaRepository contagemRodadaRepository;

    @Mock
    private ContagemRepository contagemRepository;

    @Mock
    private ItemInventarioRepository itemInventarioRepository;

    private FinalizarContagemUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new FinalizarContagemUseCase(
                validatorContagem,
                validatorInventario,
                contagemRodadaRepository,
                contagemRepository,
                itemInventarioRepository
        );
    }

    @Test
    void deveValidarConferenteEEnviarDivergenteParaRodada2() {
        UUID invId = UUID.randomUUID();
        UUID r1Id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ContagemRodada r1 = new ContagemRodada(r1Id, invId, (short) 1, false, OffsetDateTime.now(), null, null);
        ItemInventario ok = new ItemInventario(UUID.randomUUID(), invId, "7891", "S1", "Calça", 20, "UN", "A-01", 2, StatusInventarioItem.EM_CONTAGEM);
        ItemInventario div = new ItemInventario(UUID.randomUUID(), invId, "7892", "S2", "Camiseta", 15, "UN", "A-02", 3, StatusInventarioItem.EM_CONTAGEM);

        Contagem cOk = new Contagem(UUID.randomUUID(), ok.getId(), invId, r1Id, (short) 1, userId, StatusContagemLinha.PENDENTE);
        cOk.registrarQuantidade(20, UUID.randomUUID(), null, OffsetDateTime.now());
        Contagem cDiv = new Contagem(UUID.randomUUID(), div.getId(), invId, r1Id, (short) 1, userId, StatusContagemLinha.PENDENTE);
        cDiv.registrarQuantidade(10, UUID.randomUUID(), null, OffsetDateTime.now());

        when(validatorContagem.validarRodadaAberta(r1Id)).thenReturn(r1);
        when(contagemRepository.findByRodadaId(r1Id)).thenReturn(List.of(cOk, cDiv));
        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(invId)).thenReturn(List.of(ok, div));
        when(contagemRepository.findByInventarioId(invId)).thenReturn(List.of(cOk, cDiv));
        when(contagemRodadaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FinalizarContagemResult res = useCase.executar(r1Id, userId);

        assertEquals(1, res.getItensValidados());
        assertEquals(1, res.getItensParaRecontagem());
        assertEquals((short) 2, res.getProximaRodada());
        assertEquals(StatusInventarioItem.VALIDADO, ok.getStatus());
        assertEquals(StatusInventarioItem.RECONTAGEM, div.getStatus());
    }

    @Test
    void deveValidarPelaTerceiraContagemQuandoTresContagensForemDistintas() {
        UUID invId = UUID.randomUUID();
        UUID r3Id = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        ContagemRodada r3 = new ContagemRodada(r3Id, invId, (short) 3, false, OffsetDateTime.now(), null, null);
        ItemInventario item = new ItemInventario(UUID.randomUUID(), invId, "7893", "S3", "Tênis", 30, "UN", "B-01", 2, StatusInventarioItem.RECONTAGEM);

        Contagem c1 = new Contagem(UUID.randomUUID(), item.getId(), invId, UUID.randomUUID(), (short) 1, userId, StatusContagemLinha.CONTADO);
        c1.registrarQuantidade(28, UUID.randomUUID(), null, OffsetDateTime.now());
        Contagem c2 = new Contagem(UUID.randomUUID(), item.getId(), invId, UUID.randomUUID(), (short) 2, userId, StatusContagemLinha.CONTADO);
        c2.registrarQuantidade(29, UUID.randomUUID(), null, OffsetDateTime.now());
        Contagem c3 = new Contagem(UUID.randomUUID(), item.getId(), invId, r3Id, (short) 3, userId, StatusContagemLinha.CONTADO);
        c3.registrarQuantidade(27, UUID.randomUUID(), null, OffsetDateTime.now());

        when(validatorContagem.validarRodadaAberta(r3Id)).thenReturn(r3);
        when(contagemRepository.findByRodadaId(r3Id)).thenReturn(List.of(c3));
        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(invId)).thenReturn(List.of(item));
        when(contagemRepository.findByInventarioId(invId)).thenReturn(List.of(c1, c2, c3));
        when(contagemRodadaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FinalizarContagemResult res = useCase.executar(r3Id, userId);

        assertEquals(1, res.getItensValidados());
        assertEquals(0, res.getItensAnaliseSupervisor());
        assertEquals(StatusInventarioItem.VALIDADO, item.getStatus());
        assertEquals(27, item.getQuantidadeValidada());
    }

    @Test
    void deveValidarNaSegundaRodadaEFecharTerceiraAutomaticamenteQuandoBaterComSistema() {
        UUID invId = UUID.randomUUID();
        UUID r2Id = UUID.randomUUID();
        UUID user1 = UUID.randomUUID();
        UUID user2 = UUID.randomUUID();

        ContagemRodada r2 = new ContagemRodada(r2Id, invId, (short) 2, false, OffsetDateTime.now(), null, null);
        ItemInventario item = new ItemInventario(UUID.randomUUID(), invId, "7894", "S4", "Boné", 50, "UN", "C-01", 2, StatusInventarioItem.RECONTAGEM);

        Contagem c1 = new Contagem(UUID.randomUUID(), item.getId(), invId, UUID.randomUUID(), (short) 1, user1, StatusContagemLinha.CONTADO);
        c1.registrarQuantidade(49, UUID.randomUUID(), null, OffsetDateTime.now());
        Contagem c2 = new Contagem(UUID.randomUUID(), item.getId(), invId, r2Id, (short) 2, user2, StatusContagemLinha.CONTADO);
        c2.registrarQuantidade(50, UUID.randomUUID(), null, OffsetDateTime.now());

        when(validatorContagem.validarRodadaAberta(r2Id)).thenReturn(r2);
        when(contagemRepository.findByRodadaId(r2Id)).thenReturn(List.of(c2));
        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(invId)).thenReturn(List.of(item));
        when(contagemRepository.findByInventarioId(invId)).thenReturn(List.of(c1, c2));
        when(contagemRodadaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FinalizarContagemResult res = useCase.executar(r2Id, user2);

        assertEquals(1, res.getItensValidados());
        assertEquals(0, res.getItensParaRecontagem());
        assertEquals(StatusInventarioItem.VALIDADO, item.getStatus());
        assertEquals(50, item.getQuantidadeValidada());
        verify(contagemRodadaRepository, times(2)).save(any());
    }

    @Test
    void deveAbrirEFecharSegundaETerceiraRodadasAutomaticamenteQuandoPrimeiraNaoTiverDivergencia() {
        UUID invId = UUID.randomUUID();
        UUID r1Id = UUID.randomUUID();
        UUID user1 = UUID.randomUUID();

        ContagemRodada r1 = new ContagemRodada(r1Id, invId, (short) 1, false, OffsetDateTime.now(), null, null);
        ItemInventario item = new ItemInventario(UUID.randomUUID(), invId, "7895", "S5", "Camisa", 10, "UN", "A-01", 2, StatusInventarioItem.EM_CONTAGEM);
        Contagem c1 = new Contagem(UUID.randomUUID(), item.getId(), invId, r1Id, (short) 1, user1, StatusContagemLinha.CONTADO);
        c1.registrarQuantidade(10, UUID.randomUUID(), null, OffsetDateTime.now());

        when(validatorContagem.validarRodadaAberta(r1Id)).thenReturn(r1);
        when(contagemRepository.findByRodadaId(r1Id)).thenReturn(List.of(c1));
        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(invId)).thenReturn(List.of(item));
        when(contagemRepository.findByInventarioId(invId)).thenReturn(List.of(c1));
        when(contagemRodadaRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        FinalizarContagemResult res = useCase.executar(r1Id, user1);

        assertEquals(1, res.getItensValidados());
        assertEquals(0, res.getItensParaRecontagem());
        verify(contagemRodadaRepository, times(3)).save(any());
    }
}

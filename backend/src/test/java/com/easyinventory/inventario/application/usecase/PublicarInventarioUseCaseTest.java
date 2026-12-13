package com.easyinventory.inventario.application.usecase;

import com.easyinventory.contagem.infrastructure.repository.ContagemItemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.inventario.api.dto.InventarioResponse;
import com.easyinventory.inventario.application.mapper.InventarioMapper;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PublicarInventarioUseCaseTest {

    @Mock
    private ValidatorInventario validatorInventario;

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private InventarioItemRepository inventarioItemRepository;

    @Mock
    private ContagemRepository contagemRepository;

    @Mock
    private ContagemItemRepository contagemItemRepository;

    private PublicarInventarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new PublicarInventarioUseCase(
                validatorInventario,
                inventarioRepository,
                inventarioItemRepository,
                contagemRepository,
                contagemItemRepository,
                new InventarioMapper()
        );
    }

    @Test
    void devePublicarInventarioECriarContagemEtapa1() {
        UUID usuarioId = UUID.randomUUID();
        UUID inventarioId = UUID.randomUUID();
        Inventario inventario = new Inventario(
                inventarioId,
                UUID.randomUUID(),
                UUID.randomUUID(),
                "Inventário Geral",
                LocalDate.now(),
                StatusInventario.RASCUNHO,
                usuarioId,
                OffsetDateTime.now()
        );
        InventarioItem item = new InventarioItem(
                UUID.randomUUID(),
                inventarioId,
                UUID.randomUUID(),
                null,
                "Camiseta",
                15,
                StatusInventarioItem.PENDENTE
        );

        when(validatorInventario.validarAcessoInventario(inventarioId, usuarioId)).thenReturn(inventario);
        when(inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(inventarioId))
                .thenReturn(List.of(item));
        when(contagemRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inventarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InventarioResponse response = useCase.executar(inventarioId, usuarioId);

        assertEquals("PUBLICADO", response.getStatus());
        assertNotNull(response.getPublicadoEm());
        assertEquals(StatusInventarioItem.EM_CONTAGEM, item.getStatus());
        assertEquals((short) 1, item.getEtapaAtual());
        verify(contagemRepository).save(any());
        verify(contagemItemRepository).saveAll(any());
    }
}

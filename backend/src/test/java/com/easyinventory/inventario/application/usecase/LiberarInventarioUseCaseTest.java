package com.easyinventory.inventario.application.usecase;

import com.easyinventory.contagem.infrastructure.repository.ContagemRepository;
import com.easyinventory.contagem.infrastructure.repository.ContagemRodadaRepository;
import com.easyinventory.inventario.application.result.InventarioComTotalResult;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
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
class LiberarInventarioUseCaseTest {

    @Mock
    private ValidatorInventario validatorInventario;

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private ItemInventarioRepository itemInventarioRepository;

    @Mock
    private ContagemRodadaRepository contagemRodadaRepository;

    @Mock
    private ContagemRepository contagemRepository;

    private LiberarInventarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new LiberarInventarioUseCase(
                validatorInventario,
                inventarioRepository,
                itemInventarioRepository,
                contagemRodadaRepository,
                contagemRepository
        );
    }

    @Test
    void deveLiberarInventarioECriarPrimeiraRodada() {
        UUID usuarioId = UUID.randomUUID();
        UUID inventarioId = UUID.randomUUID();
        Inventario inventario = new Inventario(
                inventarioId,
                UUID.randomUUID(),
                usuarioId,
                "Inventário Geral",
                LocalDate.now(),
                StatusInventario.ABERTO,
                OffsetDateTime.now()
        );
        ItemInventario item = new ItemInventario(
                UUID.randomUUID(),
                inventarioId,
                "7890001",
                "CAM-01",
                "Camiseta",
                15,
                "UN",
                "A-01",
                2,
                StatusInventarioItem.PENDENTE
        );

        when(validatorInventario.validarAcessoInventario(inventarioId, usuarioId)).thenReturn(inventario);
        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(inventarioId)).thenReturn(List.of(item));
        when(contagemRodadaRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));
        when(inventarioRepository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        InventarioComTotalResult resultado = useCase.executar(inventarioId, usuarioId);

        assertEquals(StatusInventario.EM_CONTAGEM, resultado.getInventario().getStatus());
        assertNotNull(resultado.getInventario().getLiberadoEm());
        assertEquals(1L, resultado.getTotalItens());
        assertEquals(StatusInventarioItem.EM_CONTAGEM, item.getStatus());
        verify(contagemRodadaRepository).save(any());
        verify(contagemRepository).saveAll(any());
    }
}

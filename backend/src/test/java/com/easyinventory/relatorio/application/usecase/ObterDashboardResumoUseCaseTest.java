package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.ItemInventario;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.inventario.infrastructure.repository.ItemInventarioRepository;
import com.easyinventory.relatorio.application.result.DashboardResumoResult;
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
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ObterDashboardResumoUseCaseTest {

    @Mock
    private ValidatorCliente validatorCliente;

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private ItemInventarioRepository itemInventarioRepository;

    private ObterDashboardResumoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ObterDashboardResumoUseCase(
                validatorCliente,
                inventarioRepository,
                itemInventarioRepository
        );
    }

    @Test
    void deveCalcularKpisExatosDoCenarioDeReferencia() {
        UUID clienteId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        Inventario inv = new Inventario(
                invId, clienteId, userId, "INV-0001",
                LocalDate.now(), StatusInventario.FINALIZADO, OffsetDateTime.now()
        );

        ItemInventario camiseta = itemValidado(invId, "Camiseta", 15, 10, (short) 2);
        ItemInventario calca = itemValidado(invId, "Calça Jeans", 20, 20, (short) 1);
        ItemInventario tenis = itemValidado(invId, "Tênis", 30, 29, (short) 3);
        ItemInventario bermuda = itemValidado(invId, "Bermuda", 12, 12, (short) 1);
        ItemInventario bone = itemValidado(invId, "Boné", 50, 50, (short) 1);

        when(inventarioRepository.findByClienteIdOrderByCriadoEmDesc(clienteId)).thenReturn(List.of(inv));
        when(itemInventarioRepository.findByInventarioIdOrderByLinhaAsc(invId))
                .thenReturn(List.of(camiseta, calca, tenis, bermuda, bone));

        DashboardResumoResult res = useCase.executar(clienteId, userId);

        assertEquals(5, res.getTotalItensPrevistos());
        assertEquals(5, res.getItensValidados());
        assertEquals(0, res.getItensPendentes());
        assertEquals(6, res.getTotalFaltas());
        assertEquals(0, res.getTotalSobras());
        assertEquals(100, res.getProgressoPercentual());
        assertEquals(60, res.getAcuracidadePercentual());
    }

    private ItemInventario itemValidado(UUID invId, String nome, int sistema, int val, short rodada) {
        ItemInventario item = new ItemInventario(
                UUID.randomUUID(), invId, "789", "SKU", nome, sistema, "UN", "A-01", 2, StatusInventarioItem.EM_CONTAGEM
        );
        item.validarNaRodada(val, rodada);
        return item;
    }
}

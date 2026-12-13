package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.empresa.application.validator.ValidatorEmpresa;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.inventario.domain.model.InventarioItem;
import com.easyinventory.inventario.domain.model.StatusInventario;
import com.easyinventory.inventario.domain.model.StatusInventarioItem;
import com.easyinventory.inventario.infrastructure.repository.InventarioItemRepository;
import com.easyinventory.inventario.infrastructure.repository.InventarioRepository;
import com.easyinventory.relatorio.api.dto.DashboardResumoResponse;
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
    private ValidatorEmpresa validatorEmpresa;

    @Mock
    private InventarioRepository inventarioRepository;

    @Mock
    private InventarioItemRepository inventarioItemRepository;

    private ObterDashboardResumoUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new ObterDashboardResumoUseCase(
                validatorEmpresa,
                inventarioRepository,
                inventarioItemRepository
        );
    }

    @Test
    void deveCalcularKpisExatosDoCenarioDeReferencia() {
        UUID empresaId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();
        UUID invId = UUID.randomUUID();
        Inventario inv = new Inventario(
                invId, empresaId, UUID.randomUUID(), "INV-0001",
                LocalDate.now(), StatusInventario.ENCERRADO, userId, OffsetDateTime.now()
        );

        InventarioItem camiseta = itemValidado(invId, "Camiseta", 15, 10, (short) 2, userId);
        InventarioItem calca = itemValidado(invId, "Calça Jeans", 20, 20, (short) 1, userId);
        InventarioItem tenis = itemValidado(invId, "Tênis", 30, 29, (short) 3, userId);
        InventarioItem bermuda = itemValidado(invId, "Bermuda", 12, 12, (short) 1, userId);
        InventarioItem bone = itemValidado(invId, "Boné", 50, 50, (short) 1, userId);

        when(inventarioRepository.findByEmpresaIdOrderByCriadoEmDesc(empresaId)).thenReturn(List.of(inv));
        when(inventarioItemRepository.findByInventarioIdOrderByDescricaoSnapshotAsc(invId))
                .thenReturn(List.of(camiseta, calca, tenis, bermuda, bone));

        DashboardResumoResponse res = useCase.executar(empresaId, userId);

        assertEquals(5, res.getTotalItensPrevistos());
        assertEquals(5, res.getItensValidados());
        assertEquals(0, res.getItensPendentes());
        assertEquals(6, res.getTotalFaltas());
        assertEquals(0, res.getTotalSobras());
        assertEquals(100, res.getProgressoPercentual());
        assertEquals(60, res.getAcuracidadePercentual());
    }

    private InventarioItem itemValidado(UUID invId, String nome, int esp, int val, short etapa, UUID userId) {
        InventarioItem item = new InventarioItem(
                UUID.randomUUID(), invId, UUID.randomUUID(), null, nome, esp, StatusInventarioItem.EM_CONTAGEM
        );
        item.validarNaEtapa(val, etapa, userId, OffsetDateTime.now());
        return item;
    }
}

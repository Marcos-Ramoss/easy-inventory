package com.easyinventory.relatorio.application.usecase;

import com.easyinventory.cliente.domain.exception.ClienteNaoEncontradoException;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import com.easyinventory.inventario.application.result.DivergenciaItemResult;
import com.easyinventory.inventario.application.usecase.ListarDivergenciasUseCase;
import com.easyinventory.inventario.application.validator.ValidatorInventario;
import com.easyinventory.inventario.domain.model.Inventario;
import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import com.easyinventory.relatorio.infrastructure.pdf.GeradorRelatorioPdf;
import com.easyinventory.relatorio.infrastructure.repository.ConfiguracaoPdfClienteRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ExportarRelatorioPdfUseCase {

    private final ValidatorInventario validatorInventario;
    private final ListarDivergenciasUseCase listarDivergenciasUseCase;
    private final ClienteRepository clienteRepository;
    private final ConfiguracaoPdfClienteRepository configuracaoPdfClienteRepository;
    private final GeradorRelatorioPdf geradorRelatorioPdf;

    public ExportarRelatorioPdfUseCase(
            ValidatorInventario validatorInventario,
            ListarDivergenciasUseCase listarDivergenciasUseCase,
            ClienteRepository clienteRepository,
            ConfiguracaoPdfClienteRepository configuracaoPdfClienteRepository,
            GeradorRelatorioPdf geradorRelatorioPdf
    ) {
        this.validatorInventario = validatorInventario;
        this.listarDivergenciasUseCase = listarDivergenciasUseCase;
        this.clienteRepository = clienteRepository;
        this.configuracaoPdfClienteRepository = configuracaoPdfClienteRepository;
        this.geradorRelatorioPdf = geradorRelatorioPdf;
    }

    @Transactional(readOnly = true)
    public byte[] executar(UUID inventarioId, UUID usuarioId) {
        Inventario inventario = validatorInventario.validarAcessoInventario(inventarioId, usuarioId);
        Cliente cliente = clienteRepository.findById(inventario.getClienteId())
                .orElseThrow(() -> new ClienteNaoEncontradoException("Cliente do inventário não encontrado."));
        List<DivergenciaItemResult> itens = listarDivergenciasUseCase.executar(inventarioId, usuarioId);
        ConfiguracaoPdfCliente config = configuracaoPdfClienteRepository.findByClienteId(cliente.getId())
                .orElseGet(() -> ConfiguracaoPdfCliente.padrao(cliente.getId()));
        return geradorRelatorioPdf.gerar(inventario, cliente, itens, config);
    }
}

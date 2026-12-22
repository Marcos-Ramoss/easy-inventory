package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.application.validator.ValidatorCliente;
import com.easyinventory.common.application.result.PaginaResult;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarUsuariosClienteUseCase {

    private final ValidatorCliente validatorCliente;
    private final UsuarioRepository usuarioRepository;

    public ListarUsuariosClienteUseCase(
            ValidatorCliente validatorCliente,
            UsuarioRepository usuarioRepository
    ) {
        this.validatorCliente = validatorCliente;
        this.usuarioRepository = usuarioRepository;
    }

    @Transactional(readOnly = true)
    public List<Usuario> executar(UUID clienteId, UUID solicitanteId) {
        return executar(clienteId, solicitanteId, null, null);
    }

    @Transactional(readOnly = true)
    public List<Usuario> executar(UUID clienteId, UUID solicitanteId, String busca, String status) {
        validatorCliente.validarAcessoCliente(clienteId, solicitanteId);
        List<Usuario> usuarios = usuarioRepository.findByClienteIdOrderByNomeAsc(clienteId);

        String termo = busca != null ? busca.trim().toLowerCase() : "";
        String digitos = termo.replaceAll("\\D", "");
        String statusFiltro = status != null ? status.trim().toUpperCase() : "";

        return usuarios.stream()
                .filter(u -> statusFiltro.isEmpty() || statusFiltro.equalsIgnoreCase(u.getStatus()))
                .filter(u -> termo.isEmpty()
                        || u.getNome().toLowerCase().contains(termo)
                        || u.getEmail().toLowerCase().contains(termo)
                        || (!digitos.isEmpty() && u.getCpf() != null && u.getCpf().contains(digitos)))
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginaResult<Usuario> executarPaginado(
            UUID clienteId,
            UUID solicitanteId,
            String busca,
            String status,
            int page,
            int size
    ) {
        List<Usuario> filtrados = executar(clienteId, solicitanteId, busca, status);
        return PaginaResult.paginar(filtrados, page, size);
    }
}

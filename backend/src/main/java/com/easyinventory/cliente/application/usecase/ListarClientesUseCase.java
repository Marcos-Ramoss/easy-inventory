package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
import com.easyinventory.common.application.result.PaginaResult;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ListarClientesUseCase {

    private final UsuarioRepository usuarioRepository;
    private final ClienteRepository clienteRepository;

    public ListarClientesUseCase(
            UsuarioRepository usuarioRepository,
            ClienteRepository clienteRepository
    ) {
        this.usuarioRepository = usuarioRepository;
        this.clienteRepository = clienteRepository;
    }

    @Transactional(readOnly = true)
    public List<Cliente> executar(UUID usuarioId, String busca) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        List<Cliente> clientes = usuario.getPerfil() == PerfilUsuario.ADMIN
                ? clienteRepository.findAll(Sort.by("nome"))
                : clienteRepository.findById(usuario.getClienteId()).map(List::of).orElse(List.of());

        if (busca == null || busca.isBlank()) {
            return clientes;
        }
        String termo = busca.trim().toLowerCase();
        String digitos = termo.replaceAll("\\D", "");
        return clientes.stream()
                .filter(c -> c.getNome().toLowerCase().contains(termo)
                        || (!digitos.isEmpty() && c.getCnpj() != null && c.getCnpj().contains(digitos)))
                .toList();
    }

    @Transactional(readOnly = true)
    public PaginaResult<Cliente> executarPaginado(UUID usuarioId, String busca, int page, int size) {
        List<Cliente> filtrados = executar(usuarioId, busca);
        return PaginaResult.paginar(filtrados, page, size);
    }
}

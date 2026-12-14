package com.easyinventory.cliente.application.usecase;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.auth.infrastructure.repository.UsuarioRepository;
import com.easyinventory.cliente.domain.model.Cliente;
import com.easyinventory.cliente.infrastructure.repository.ClienteRepository;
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
    public List<Cliente> executar(UUID usuarioId) {
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        if (usuario.getPerfil() == PerfilUsuario.ADMIN) {
            return clienteRepository.findAll(Sort.by("nome"));
        }
        return clienteRepository.findById(usuario.getClienteId())
                .map(List::of)
                .orElse(List.of());
    }
}

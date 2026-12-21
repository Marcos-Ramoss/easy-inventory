package com.easyinventory.cliente.application.mapper;

import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.cliente.api.dto.AtualizarClienteRequest;
import com.easyinventory.cliente.api.dto.AtualizarUsuarioClienteRequest;
import com.easyinventory.cliente.api.dto.ClienteResponse;
import com.easyinventory.cliente.api.dto.CriarClienteRequest;
import com.easyinventory.cliente.api.dto.CriarUsuarioClienteRequest;
import com.easyinventory.cliente.api.dto.UsuarioClienteResponse;
import com.easyinventory.cliente.application.command.AtualizarClienteCommand;
import com.easyinventory.cliente.application.command.AtualizarUsuarioClienteCommand;
import com.easyinventory.cliente.application.command.CriarClienteCommand;
import com.easyinventory.cliente.application.command.CriarUsuarioClienteCommand;
import com.easyinventory.cliente.domain.model.Cliente;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ClienteMapper {

    public CriarClienteCommand toCommand(CriarClienteRequest request) {
        return new CriarClienteCommand(
                request.getNome().trim(),
                request.getCnpj() != null ? request.getCnpj().trim() : null
        );
    }

    public AtualizarClienteCommand toCommand(UUID clienteId, AtualizarClienteRequest request) {
        return new AtualizarClienteCommand(
                clienteId,
                request.getNome().trim(),
                request.getCnpj() != null ? request.getCnpj().trim() : null,
                request.getStatus().trim().toUpperCase()
        );
    }

    public CriarUsuarioClienteCommand toCommand(UUID clienteId, CriarUsuarioClienteRequest request, UUID solicitanteId) {
        return new CriarUsuarioClienteCommand(
                clienteId,
                request.getNome().trim(),
                request.getCpf() != null ? request.getCpf().trim() : null,
                request.getEmail().trim().toLowerCase(),
                request.getSenha(),
                request.getPerfil(),
                solicitanteId
        );
    }

    public AtualizarUsuarioClienteCommand toCommand(
            UUID clienteId,
            UUID usuarioId,
            AtualizarUsuarioClienteRequest request,
            UUID solicitanteId
    ) {
        return new AtualizarUsuarioClienteCommand(
                clienteId,
                usuarioId,
                request.getNome().trim(),
                request.getCpf() != null ? request.getCpf().trim() : null,
                request.getPerfil(),
                request.getStatus().trim().toUpperCase(),
                request.getNovaSenha(),
                solicitanteId
        );
    }

    public ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNome(),
                cliente.getCnpj(),
                cliente.getStatus()
        );
    }

    public UsuarioClienteResponse toUsuarioResponse(Usuario usuario) {
        return new UsuarioClienteResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getCpf(),
                usuario.getEmail(),
                usuario.getPerfil().name(),
                usuario.getStatus()
        );
    }
}

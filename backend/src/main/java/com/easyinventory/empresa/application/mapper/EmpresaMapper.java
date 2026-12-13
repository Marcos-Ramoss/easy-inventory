package com.easyinventory.empresa.application.mapper;

import com.easyinventory.auth.domain.model.PerfilUsuario;
import com.easyinventory.auth.domain.model.Usuario;
import com.easyinventory.empresa.api.dto.EmpresaResponse;
import com.easyinventory.empresa.api.dto.EstoqueResponse;
import com.easyinventory.empresa.api.dto.UsuarioEmpresaResponse;
import com.easyinventory.empresa.domain.model.Empresa;
import com.easyinventory.empresa.domain.model.Estoque;
import org.springframework.stereotype.Component;

@Component
public class EmpresaMapper {

    public EmpresaResponse toResponse(Empresa empresa) {
        return new EmpresaResponse(
                empresa.getId(),
                empresa.getNome(),
                empresa.getDocumento(),
                empresa.getStatus()
        );
    }

    public EstoqueResponse toEstoqueResponse(Estoque estoque) {
        return new EstoqueResponse(
                estoque.getId(),
                estoque.getEmpresaId(),
                estoque.getNome(),
                estoque.getEndereco()
        );
    }

    public UsuarioEmpresaResponse toUsuarioEmpresaResponse(Usuario usuario, PerfilUsuario perfilNaEmpresa) {
        return new UsuarioEmpresaResponse(
                usuario.getId(),
                usuario.getNome(),
                usuario.getEmail(),
                perfilNaEmpresa.name()
        );
    }
}

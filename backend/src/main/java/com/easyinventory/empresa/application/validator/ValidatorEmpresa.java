package com.easyinventory.empresa.application.validator;

import com.easyinventory.empresa.domain.exception.AcessoEmpresaNegadoException;
import com.easyinventory.empresa.domain.exception.EmpresaNaoEncontradaException;
import com.easyinventory.empresa.domain.exception.EstoqueNaoEncontradoException;
import com.easyinventory.empresa.domain.model.Estoque;
import com.easyinventory.empresa.infrastructure.repository.EmpresaRepository;
import com.easyinventory.empresa.infrastructure.repository.EmpresaUsuarioRepository;
import com.easyinventory.empresa.infrastructure.repository.EstoqueRepository;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class ValidatorEmpresa {

    private final EmpresaRepository empresaRepository;
    private final EmpresaUsuarioRepository empresaUsuarioRepository;
    private final EstoqueRepository estoqueRepository;

    public ValidatorEmpresa(
            EmpresaRepository empresaRepository,
            EmpresaUsuarioRepository empresaUsuarioRepository,
            EstoqueRepository estoqueRepository
    ) {
        this.empresaRepository = empresaRepository;
        this.empresaUsuarioRepository = empresaUsuarioRepository;
        this.estoqueRepository = estoqueRepository;
    }

    public void validarAcessoEmpresa(UUID empresaId, UUID usuarioId) {
        if (!empresaRepository.existsById(empresaId)) {
            throw new EmpresaNaoEncontradaException("Empresa não encontrada.");
        }
        if (!empresaUsuarioRepository.existsByEmpresaIdAndUsuarioId(empresaId, usuarioId)) {
            throw new AcessoEmpresaNegadoException("Usuário não possui acesso à empresa informada.");
        }
    }

    public Estoque validarEstoqueDaEmpresa(UUID estoqueId, UUID empresaId) {
        return estoqueRepository.findByIdAndEmpresaId(estoqueId, empresaId)
                .orElseThrow(() -> new EstoqueNaoEncontradoException("Estoque não encontrado para a empresa informada."));
    }
}

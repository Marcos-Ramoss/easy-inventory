package com.easyinventory.relatorio.infrastructure.repository;

import com.easyinventory.relatorio.domain.model.ConfiguracaoPdfCliente;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ConfiguracaoPdfClienteRepository extends JpaRepository<ConfiguracaoPdfCliente, UUID> {

    Optional<ConfiguracaoPdfCliente> findByClienteId(UUID clienteId);
}

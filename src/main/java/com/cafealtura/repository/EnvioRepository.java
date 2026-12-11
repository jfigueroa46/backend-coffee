package com.cafealtura.repository;

import com.cafealtura.entity.Envio;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface EnvioRepository extends JpaRepository<Envio, Long> {

    boolean existsByPedidoId(Long idPedido);

    Optional<Envio> findByPedidoId(Long idPedido);
}

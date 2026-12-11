package com.cafealtura.repository;

import com.cafealtura.entity.EstadoLote;
import com.cafealtura.entity.Lote;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface LoteRepository extends JpaRepository<Lote, Long> {

    /**
     * Lote más antiguo (FIFO por fecha de tostión) con stock suficiente.
     * PESSIMISTIC_WRITE equivale a SELECT ... FOR UPDATE: si dos clientes piden el último
     * paquete a la vez, el segundo espera a que el primero termine y ya no lo encuentra.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Lote l where l.producto.id = :idProducto and l.estado = :estado "
            + "and l.stock >= :cantidad order by l.fechaTostion asc, l.id asc")
    List<Lote> buscarFifoConBloqueo(@Param("idProducto") Long idProducto,
                                    @Param("estado") EstadoLote estado,
                                    @Param("cantidad") int cantidad,
                                    Pageable pageable);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Lote l where l.id = :id")
    Optional<Lote> buscarConBloqueo(@Param("id") Long id);

    @Query("select l.producto.id, sum(l.stock) from Lote l "
            + "where l.estado = :estado group by l.producto.id")
    List<Object[]> stockPorProducto(@Param("estado") EstadoLote estado);

    @Query("select l from Lote l join fetch l.producto order by l.id")
    List<Lote> listarConProducto();
}

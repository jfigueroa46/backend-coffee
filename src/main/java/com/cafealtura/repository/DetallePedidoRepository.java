package com.cafealtura.repository;

import com.cafealtura.entity.DetallePedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface DetallePedidoRepository extends JpaRepository<DetallePedido, Long> {

    /** Devuelve filas [id_lote, cantidad total] ordenadas por lote, sin cargar las entidades. */
    @Query("select d.lote.id, sum(d.cantidad) from DetallePedido d "
            + "where d.pedido.id = :idPedido group by d.lote.id order by d.lote.id")
    List<Object[]> cantidadesPorLote(@Param("idPedido") Long idPedido);
}

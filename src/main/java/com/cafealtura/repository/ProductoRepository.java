package com.cafealtura.repository;

import com.cafealtura.entity.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("select p from Producto p where p.activo = true order by p.nombre, p.presentacionG")
    List<Producto> listarActivos();
}

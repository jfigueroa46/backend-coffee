package com.cafealtura.repository;

import com.cafealtura.entity.Cliente;
import com.cafealtura.entity.TipoDoc;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    boolean existsByTipoDocAndNumDoc(TipoDoc tipoDoc, String numDoc);

    boolean existsByEmail(String email);
}

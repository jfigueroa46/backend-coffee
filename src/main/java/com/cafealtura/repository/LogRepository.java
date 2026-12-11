package com.cafealtura.repository;

import com.cafealtura.entity.LogTransaccion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LogRepository extends JpaRepository<LogTransaccion, Long> {

    List<LogTransaccion> findTop100ByOrderByIdDesc();
}

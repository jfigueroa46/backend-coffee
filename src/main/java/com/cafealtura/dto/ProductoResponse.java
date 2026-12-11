package com.cafealtura.dto;

import com.cafealtura.entity.Molienda;

import java.math.BigDecimal;

public record ProductoResponse(Long idProducto, String nombre, Molienda molienda,
                               Integer presentacionG, BigDecimal precio, Integer stockTotal) {
}

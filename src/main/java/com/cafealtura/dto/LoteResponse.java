package com.cafealtura.dto;

import com.cafealtura.entity.EstadoLote;
import com.cafealtura.entity.Molienda;

import java.time.LocalDate;

public record LoteResponse(Long idLote, String codigoLote, String producto, Molienda molienda,
                           Integer presentacionG, LocalDate fechaTostion, Integer stock, EstadoLote estado) {
}

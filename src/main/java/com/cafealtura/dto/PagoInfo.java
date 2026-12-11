package com.cafealtura.dto;

import com.cafealtura.entity.EstadoPago;
import com.cafealtura.entity.MetodoPago;

import java.math.BigDecimal;

public record PagoInfo(Long idPago, MetodoPago metodo, BigDecimal valor,
                       EstadoPago estado, String referenciaPasarela) {
}

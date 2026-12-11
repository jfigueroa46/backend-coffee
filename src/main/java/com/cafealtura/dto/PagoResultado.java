package com.cafealtura.dto;

import com.cafealtura.entity.EstadoPago;
import com.cafealtura.entity.EstadoPedido;

public record PagoResultado(Long idPago, EstadoPago pago, EstadoPedido pedido) {
}

package com.cafealtura.dto;

import com.cafealtura.entity.EstadoPedido;

import java.math.BigDecimal;

public record PedidoResponse(Long idPedido, BigDecimal subtotal, BigDecimal costoEnvio,
                             BigDecimal total, EstadoPedido estado) {
}

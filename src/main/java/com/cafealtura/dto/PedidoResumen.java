package com.cafealtura.dto;

import com.cafealtura.entity.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResumen(Long idPedido, Long idCliente, String cliente, String ciudad,
                            EstadoPedido estado, LocalDateTime fechaPedido,
                            BigDecimal subtotal, BigDecimal costoEnvio, BigDecimal total) {
}

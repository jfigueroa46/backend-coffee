package com.cafealtura.dto;

import com.cafealtura.entity.EstadoPedido;

public record CancelacionResponse(EstadoPedido estado, boolean stockDevuelto) {
}

package com.cafealtura.dto;

import java.util.List;

public record PedidoDetalleResponse(PedidoResumen pedido, List<ItemDetalle> items,
                                    PagoInfo pago, EnvioInfo envio) {
}

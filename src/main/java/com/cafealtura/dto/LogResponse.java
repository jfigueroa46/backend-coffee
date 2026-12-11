package com.cafealtura.dto;

import com.cafealtura.entity.ResultadoTx;

import java.time.LocalDateTime;

public record LogResponse(Long idLog, String codigoTx, Long idPedido, String descripcion,
                          ResultadoTx resultado, LocalDateTime fecha) {
}

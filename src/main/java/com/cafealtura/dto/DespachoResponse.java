package com.cafealtura.dto;

import com.cafealtura.entity.EstadoEnvio;

public record DespachoResponse(Long idEnvio, EstadoEnvio estadoEnvio) {
}

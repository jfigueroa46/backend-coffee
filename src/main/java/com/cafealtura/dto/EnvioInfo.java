package com.cafealtura.dto;

import com.cafealtura.entity.EstadoEnvio;

public record EnvioInfo(Long idEnvio, String transportadora, String numeroGuia, EstadoEnvio estadoEnvio) {
}

package com.cafealtura.dto;

import com.cafealtura.entity.MetodoPago;
import jakarta.validation.constraints.NotNull;

public record PagoRequest(@NotNull MetodoPago metodo, String tokenPasarela) {
}

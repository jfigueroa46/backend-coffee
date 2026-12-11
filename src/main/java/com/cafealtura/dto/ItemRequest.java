package com.cafealtura.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record ItemRequest(@NotNull Long idProducto, @NotNull @Positive Integer cantidad) {
}

package com.cafealtura.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record DespachoRequest(@NotNull Long idTransportadora, @NotBlank @Size(max = 30) String numeroGuia) {
}

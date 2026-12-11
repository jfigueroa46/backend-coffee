package com.cafealtura.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DireccionRequest(
        @NotBlank @Size(max = 40) String departamento,
        @NotBlank @Size(max = 60) String ciudad,
        @NotBlank @Size(max = 150) String direccion,
        @Size(max = 60) String barrio) {
}

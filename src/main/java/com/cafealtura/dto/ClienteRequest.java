package com.cafealtura.dto;

import com.cafealtura.entity.TipoCliente;
import com.cafealtura.entity.TipoDoc;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record ClienteRequest(
        @NotNull TipoCliente tipoCliente,
        @NotNull TipoDoc tipoDoc,
        @NotBlank @Size(max = 20) String numDoc,
        @NotBlank @Size(max = 120) String nombre,
        @NotBlank @Email @Size(max = 120) String email,
        @Size(max = 15) String telefono,
        @NotNull @Valid DireccionRequest direccion) {
}

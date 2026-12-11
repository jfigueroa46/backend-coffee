package com.cafealtura.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record PedidoRequest(
        @NotNull Long idCliente,
        @NotNull Long idDireccion,
        @NotEmpty @Valid List<ItemRequest> items) {
}

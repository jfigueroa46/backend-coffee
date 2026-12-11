package com.cafealtura.dto;

import java.math.BigDecimal;

public record ItemDetalle(String producto, String molienda, Integer presentacionG, String codigoLote,
                          Integer cantidad, BigDecimal precioUnitario, BigDecimal subtotal) {
}

package com.cafealtura.exception;

import lombok.Getter;

/** Error de regla de negocio. El código es el HTTP que verá el frontend (404, 409, 402...). */
@Getter
public class NegocioException extends RuntimeException {

    private final int codigo;

    public NegocioException(int codigo, String mensaje) {
        super(mensaje);
        this.codigo = codigo;
    }
}

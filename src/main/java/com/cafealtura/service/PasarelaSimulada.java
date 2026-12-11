package com.cafealtura.service;

import com.cafealtura.entity.MetodoPago;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.UUID;

/** Pasarela de pagos de mentiras para el demo. Rechaza el cobro si el token es "RECHAZAR". */
@Slf4j
@Component
public class PasarelaSimulada {

    public record Respuesta(boolean aprobado, String referencia) {
    }

    public Respuesta cobrar(MetodoPago metodo, BigDecimal valor, String token) {
        if (token != null && token.equalsIgnoreCase("RECHAZAR")) {
            log.info("Pasarela: cobro de {} por {} RECHAZADO", metodo, valor);
            return new Respuesta(false, null);
        }
        String referencia = "SIM-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase();
        log.info("Pasarela: cobro de {} por {} APROBADO ({})", metodo, valor, referencia);
        return new Respuesta(true, referencia);
    }

    public void reversar(String referencia) {
        log.info("Pasarela: reverso de {} confirmado", referencia);
    }
}

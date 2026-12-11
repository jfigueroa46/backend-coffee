package com.cafealtura.service;

import com.cafealtura.dto.PagoRequest;
import com.cafealtura.dto.PagoResultado;
import com.cafealtura.entity.EstadoPago;
import com.cafealtura.entity.EstadoPedido;
import com.cafealtura.entity.MetodoPago;
import com.cafealtura.entity.Pago;
import com.cafealtura.entity.Pedido;
import com.cafealtura.entity.ResultadoTx;
import com.cafealtura.exception.NegocioException;
import com.cafealtura.repository.PagoRepository;
import com.cafealtura.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PedidoRepository pedidoRepo;
    private final PagoRepository pagoRepo;
    private final PasarelaSimulada pasarela;
    private final LogService logService;
    private final TransactionTemplate tx;

    /**
     * T3: registrar el pago.
     * Este método NO es @Transactional a propósito: la pasarela es un servicio externo y no
     * conviene mantener bloqueos en la base de datos mientras esperamos su respuesta.
     * Primero se cobra y solo si la pasarela aprueba se abre la transacción de BD (confirmar).
     */
    public PagoResultado pagar(Long idPedido, PagoRequest req) {
        Pedido pedido = pedidoRepo.findById(idPedido)
                .orElseThrow(() -> new NegocioException(404, "El pedido " + idPedido + " no existe"));
        if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
            throw new NegocioException(409, "El pedido no admite pago (estado " + pedido.getEstado() + ")");
        }

        String referencia = null;
        if (req.metodo() != MetodoPago.CONTRAENTREGA) {
            PasarelaSimulada.Respuesta respuesta = pasarela.cobrar(req.metodo(), pedido.getTotal(), req.tokenPasarela());
            if (!respuesta.aprobado()) {
                logService.registrarDirecto("T3", idPedido,
                        "Pago " + req.metodo() + " rechazado por la pasarela; el pedido sigue PENDIENTE",
                        ResultadoTx.ROLLBACK);
                throw new NegocioException(402, "La pasarela rechazó el pago. Intenta con otro método.");
            }
            referencia = respuesta.referencia();
        }

        final String referenciaFinal = referencia;
        return tx.execute(status -> confirmar(idPedido, req.metodo(), referenciaFinal));
    }

    /** Parte transaccional de T3: inserta el pago y pasa el pedido a PAGADO. */
    private PagoResultado confirmar(Long idPedido, MetodoPago metodo, String referencia) {
        LogService.Registro reg = logService.alTerminar("T3");
        reg.pedido(idPedido);
        try {
            // Se vuelve a leer con bloqueo: entre el cobro y aquí otro proceso pudo cambiar el pedido
            Pedido pedido = pedidoRepo.buscarConBloqueo(idPedido)
                    .orElseThrow(() -> new NegocioException(404, "El pedido " + idPedido + " no existe"));
            if (pedido.getEstado() != EstadoPedido.PENDIENTE) {
                throw new NegocioException(409, "El pedido ya no está pendiente (estado " + pedido.getEstado() + ")");
            }

            Pago pago = new Pago();
            pago.setPedido(pedido);
            pago.setMetodo(metodo);
            pago.setValor(pedido.getTotal());
            // Contraentrega: el cobro se confirma al entregar, por eso el pago queda PENDIENTE
            pago.setEstado(metodo == MetodoPago.CONTRAENTREGA ? EstadoPago.PENDIENTE : EstadoPago.APROBADO);
            pago.setReferenciaPasarela(referencia);
            pagoRepo.save(pago);

            pedido.setEstado(EstadoPedido.PAGADO);

            reg.exito("Pago " + metodo + " por $" + pedido.getTotal().toBigInteger() + " registrado; pedido PAGADO");
            return new PagoResultado(pago.getId(), pago.getEstado(), pedido.getEstado());
        } catch (RuntimeException e) {
            reg.fallo(e.getMessage());
            throw e;
        }
    }
}

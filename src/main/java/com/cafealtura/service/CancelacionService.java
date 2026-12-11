package com.cafealtura.service;

import com.cafealtura.dto.CancelacionResponse;
import com.cafealtura.entity.EstadoLote;
import com.cafealtura.entity.EstadoPago;
import com.cafealtura.entity.EstadoPedido;
import com.cafealtura.entity.Lote;
import com.cafealtura.entity.Pago;
import com.cafealtura.entity.Pedido;
import com.cafealtura.exception.NegocioException;
import com.cafealtura.repository.DetallePedidoRepository;
import com.cafealtura.repository.EnvioRepository;
import com.cafealtura.repository.LoteRepository;
import com.cafealtura.repository.PagoRepository;
import com.cafealtura.repository.PedidoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CancelacionService {

    private final PedidoRepository pedidoRepo;
    private final DetallePedidoRepository detalleRepo;
    private final LoteRepository loteRepo;
    private final PagoRepository pagoRepo;
    private final EnvioRepository envioRepo;
    private final PasarelaSimulada pasarela;
    private final LogService logService;

    /** T4: cancelar el pedido, devolver el stock a los lotes y reversar el pago. */
    @Transactional
    public CancelacionResponse cancelar(Long idPedido, String motivo) {
        LogService.Registro reg = logService.alTerminar("T4");
        reg.pedido(idPedido);
        try {
            Pedido pedido = pedidoRepo.buscarConBloqueo(idPedido)
                    .orElseThrow(() -> new NegocioException(404, "El pedido " + idPedido + " no existe"));

            boolean estadoValido = pedido.getEstado() == EstadoPedido.PENDIENTE
                    || pedido.getEstado() == EstadoPedido.PAGADO;
            if (!estadoValido || envioRepo.existsByPedidoId(idPedido)) {
                throw new NegocioException(409, "No se puede cancelar: el pedido está "
                        + pedido.getEstado() + " o ya tiene envío");
            }

            // Devolver stock. Los lotes se bloquean en orden de id para evitar bloqueos cruzados
            for (Object[] fila : detalleRepo.cantidadesPorLote(idPedido)) {
                Long idLote = ((Number) fila[0]).longValue();
                int cantidad = ((Number) fila[1]).intValue();
                Lote lote = loteRepo.buscarConBloqueo(idLote)
                        .orElseThrow(() -> new NegocioException(404, "El lote " + idLote + " no existe"));
                lote.setStock(lote.getStock() + cantidad);
                if (lote.getEstado() == EstadoLote.AGOTADO) {
                    lote.setEstado(EstadoLote.DISPONIBLE);
                }
            }

            // Reversar pagos
            List<String> referenciasParaReversar = new ArrayList<>();
            for (Pago pago : pagoRepo.findByPedidoId(idPedido)) {
                if (pago.getEstado() == EstadoPago.REVERSADO) {
                    continue;
                }
                if (pago.getEstado() == EstadoPago.APROBADO && pago.getReferenciaPasarela() != null) {
                    referenciasParaReversar.add(pago.getReferenciaPasarela());
                }
                pago.setEstado(EstadoPago.REVERSADO);
            }

            pedido.setEstado(EstadoPedido.CANCELADO);

            // El reverso en la pasarela se pide solo si la transacción de BD termina con COMMIT
            if (!referenciasParaReversar.isEmpty()) {
                TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                    @Override
                    public void afterCommit() {
                        referenciasParaReversar.forEach(pasarela::reversar);
                    }
                });
            }

            reg.exito("Pedido #" + idPedido + " cancelado; stock devuelto"
                    + (motivo != null && !motivo.isBlank() ? ". Motivo: " + motivo : ""));
            return new CancelacionResponse(pedido.getEstado(), true);
        } catch (RuntimeException e) {
            reg.fallo(e.getMessage());
            throw e;
        }
    }
}

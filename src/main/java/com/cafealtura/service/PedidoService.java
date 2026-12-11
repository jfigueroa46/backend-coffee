package com.cafealtura.service;

import com.cafealtura.dto.EnvioInfo;
import com.cafealtura.dto.ItemDetalle;
import com.cafealtura.dto.ItemRequest;
import com.cafealtura.dto.PagoInfo;
import com.cafealtura.dto.PedidoDetalleResponse;
import com.cafealtura.dto.PedidoRequest;
import com.cafealtura.dto.PedidoResponse;
import com.cafealtura.dto.PedidoResumen;
import com.cafealtura.entity.Cliente;
import com.cafealtura.entity.DetallePedido;
import com.cafealtura.entity.Direccion;
import com.cafealtura.entity.EstadoLote;
import com.cafealtura.entity.EstadoPedido;
import com.cafealtura.entity.Lote;
import com.cafealtura.entity.Pago;
import com.cafealtura.entity.Pedido;
import com.cafealtura.entity.Producto;
import com.cafealtura.exception.NegocioException;
import com.cafealtura.repository.ClienteRepository;
import com.cafealtura.repository.DireccionRepository;
import com.cafealtura.repository.EnvioRepository;
import com.cafealtura.repository.LoteRepository;
import com.cafealtura.repository.PagoRepository;
import com.cafealtura.repository.PedidoRepository;
import com.cafealtura.repository.ProductoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PedidoService {

    private static final BigDecimal ENVIO_ARMENIA = new BigDecimal("6000");
    private static final BigDecimal ENVIO_NACIONAL = new BigDecimal("15000");

    private final ClienteRepository clienteRepo;
    private final DireccionRepository direccionRepo;
    private final ProductoRepository productoRepo;
    private final LoteRepository loteRepo;
    private final PedidoRepository pedidoRepo;
    private final PagoRepository pagoRepo;
    private final EnvioRepository envioRepo;
    private final LogService logService;

    /**
     * T2: crear el pedido y descontar el stock.
     * Si cualquier ítem no tiene stock se lanza NegocioException y Spring hace ROLLBACK de todo:
     * el pedido, los detalles y los descuentos de stock ya hechos desaparecen.
     */
    @Transactional
    public PedidoResponse crear(PedidoRequest req) {
        LogService.Registro reg = logService.alTerminar("T2");
        try {
            Cliente cliente = clienteRepo.findById(req.idCliente())
                    .orElseThrow(() -> new NegocioException(404, "El cliente no existe"));
            Direccion direccion = direccionRepo.findById(req.idDireccion())
                    .orElseThrow(() -> new NegocioException(404, "La dirección no existe"));
            if (!direccion.getCliente().getId().equals(cliente.getId())) {
                throw new NegocioException(409, "La dirección no pertenece a ese cliente");
            }

            Pedido pedido = new Pedido();
            pedido.setCliente(cliente);
            pedido.setDireccion(direccion);
            pedido.setEstado(EstadoPedido.PENDIENTE);
            pedido.setCostoEnvio(calcularEnvio(direccion));
            pedidoRepo.save(pedido);
            reg.pedido(pedido.getId());

            // Se procesan en orden de producto para que dos pedidos a la vez no se bloqueen entre sí
            List<ItemRequest> items = req.items().stream()
                    .sorted(Comparator.comparing(ItemRequest::idProducto))
                    .toList();

            BigDecimal subtotal = BigDecimal.ZERO;
            for (ItemRequest item : items) {
                Producto producto = productoRepo.findById(item.idProducto())
                        .filter(p -> Boolean.TRUE.equals(p.getActivo()))
                        .orElseThrow(() -> new NegocioException(404, "El producto " + item.idProducto() + " no existe"));

                // Lote más antiguo con stock suficiente, bloqueado con FOR UPDATE
                Lote lote = loteRepo.buscarFifoConBloqueo(producto.getId(), EstadoLote.DISPONIBLE,
                                item.cantidad(), PageRequest.of(0, 1))
                        .stream().findFirst()
                        .orElseThrow(() -> new NegocioException(409, "Producto agotado: " + producto.getNombre()
                                + " " + producto.getPresentacionG() + " g (" + producto.getMolienda().name().toLowerCase() + ")"));

                lote.setStock(lote.getStock() - item.cantidad());
                if (lote.getStock() == 0) {
                    lote.setEstado(EstadoLote.AGOTADO);
                }

                DetallePedido detalle = new DetallePedido();
                detalle.setPedido(pedido);
                detalle.setLote(lote);
                detalle.setCantidad(item.cantidad());
                detalle.setPrecioUnitario(producto.getPrecio());
                pedido.getDetalles().add(detalle);

                subtotal = subtotal.add(producto.getPrecio().multiply(BigDecimal.valueOf(item.cantidad())));
            }

            pedido.setSubtotal(subtotal);
            pedido.setTotal(subtotal.add(pedido.getCostoEnvio()));

            reg.exito("Pedido #" + pedido.getId() + " creado con " + items.size()
                    + " ítem(s) por $" + pedido.getTotal().toBigInteger());
            return new PedidoResponse(pedido.getId(), pedido.getSubtotal(), pedido.getCostoEnvio(),
                    pedido.getTotal(), pedido.getEstado());
        } catch (RuntimeException e) {
            reg.fallo(e.getMessage());
            throw e;
        }
    }

    @Transactional(readOnly = true)
    public PedidoDetalleResponse consultar(Long idPedido) {
        Pedido p = pedidoRepo.findById(idPedido)
                .orElseThrow(() -> new NegocioException(404, "El pedido " + idPedido + " no existe"));

        PedidoResumen resumen = new PedidoResumen(p.getId(), p.getCliente().getId(), p.getCliente().getNombre(),
                p.getDireccion().getCiudad(), p.getEstado(), p.getFechaPedido(),
                p.getSubtotal(), p.getCostoEnvio(), p.getTotal());

        List<ItemDetalle> items = p.getDetalles().stream()
                .map(d -> new ItemDetalle(
                        d.getLote().getProducto().getNombre(),
                        d.getLote().getProducto().getMolienda().name(),
                        d.getLote().getProducto().getPresentacionG(),
                        d.getLote().getCodigoLote(),
                        d.getCantidad(),
                        d.getPrecioUnitario(),
                        d.getPrecioUnitario().multiply(BigDecimal.valueOf(d.getCantidad()))))
                .toList();

        PagoInfo pago = pagoRepo.findByPedidoId(idPedido).stream()
                .max(Comparator.comparing(Pago::getId))
                .map(x -> new PagoInfo(x.getId(), x.getMetodo(), x.getValor(), x.getEstado(), x.getReferenciaPasarela()))
                .orElse(null);

        EnvioInfo envio = envioRepo.findByPedidoId(idPedido)
                .map(e -> new EnvioInfo(e.getId(), e.getTransportadora().getNombre(), e.getNumeroGuia(), e.getEstadoEnvio()))
                .orElse(null);

        return new PedidoDetalleResponse(resumen, items, pago, envio);
    }

    private BigDecimal calcularEnvio(Direccion direccion) {
        return "Armenia".equalsIgnoreCase(direccion.getCiudad()) ? ENVIO_ARMENIA : ENVIO_NACIONAL;
    }
}

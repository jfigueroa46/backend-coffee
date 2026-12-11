package com.cafealtura.service;

import com.cafealtura.dto.DespachoRequest;
import com.cafealtura.dto.DespachoResponse;
import com.cafealtura.entity.Envio;
import com.cafealtura.entity.EstadoEnvio;
import com.cafealtura.entity.EstadoPedido;
import com.cafealtura.entity.Pedido;
import com.cafealtura.entity.Transportadora;
import com.cafealtura.exception.NegocioException;
import com.cafealtura.repository.EnvioRepository;
import com.cafealtura.repository.PedidoRepository;
import com.cafealtura.repository.TransportadoraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class DespachoService {

    private final PedidoRepository pedidoRepo;
    private final TransportadoraRepository transportadoraRepo;
    private final EnvioRepository envioRepo;

    /** El administrador registra la guía de la transportadora y el pedido pasa a EN_DESPACHO. */
    @Transactional
    public DespachoResponse despachar(Long idPedido, DespachoRequest req) {
        Pedido pedido = pedidoRepo.buscarConBloqueo(idPedido)
                .orElseThrow(() -> new NegocioException(404, "El pedido " + idPedido + " no existe"));
        if (pedido.getEstado() != EstadoPedido.PAGADO) {
            throw new NegocioException(409, "Solo se despachan pedidos PAGADOS (estado actual: " + pedido.getEstado() + ")");
        }
        Transportadora transportadora = transportadoraRepo.findById(req.idTransportadora())
                .orElseThrow(() -> new NegocioException(404, "La transportadora no existe"));

        Envio envio = new Envio();
        envio.setPedido(pedido);
        envio.setTransportadora(transportadora);
        envio.setNumeroGuia(req.numeroGuia());
        envio.setEstadoEnvio(EstadoEnvio.ALISTAMIENTO);
        envio.setFechaDespacho(LocalDateTime.now());
        envioRepo.save(envio);

        pedido.setEstado(EstadoPedido.EN_DESPACHO);
        return new DespachoResponse(envio.getId(), envio.getEstadoEnvio());
    }
}

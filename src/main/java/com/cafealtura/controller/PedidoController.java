package com.cafealtura.controller;

import com.cafealtura.dto.CancelacionRequest;
import com.cafealtura.dto.CancelacionResponse;
import com.cafealtura.dto.DespachoRequest;
import com.cafealtura.dto.DespachoResponse;
import com.cafealtura.dto.PagoRequest;
import com.cafealtura.dto.PagoResultado;
import com.cafealtura.dto.PedidoDetalleResponse;
import com.cafealtura.dto.PedidoRequest;
import com.cafealtura.dto.PedidoResponse;
import com.cafealtura.service.CancelacionService;
import com.cafealtura.service.DespachoService;
import com.cafealtura.service.PagoService;
import com.cafealtura.service.PedidoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
public class PedidoController {

    private final PedidoService pedidoService;
    private final PagoService pagoService;
    private final CancelacionService cancelacionService;
    private final DespachoService despachoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PedidoResponse crear(@Valid @RequestBody PedidoRequest req) {
        return pedidoService.crear(req);
    }

    @GetMapping("/{id}")
    public PedidoDetalleResponse consultar(@PathVariable Long id) {
        return pedidoService.consultar(id);
    }

    @PostMapping("/{id}/pago")
    public PagoResultado pagar(@PathVariable Long id, @Valid @RequestBody PagoRequest req) {
        return pagoService.pagar(id, req);
    }

    @PostMapping("/{id}/cancelacion")
    public CancelacionResponse cancelar(@PathVariable Long id,
                                        @RequestBody(required = false) CancelacionRequest req) {
        return cancelacionService.cancelar(id, req == null ? null : req.motivo());
    }

    @PostMapping("/{id}/despacho")
    public DespachoResponse despachar(@PathVariable Long id, @Valid @RequestBody DespachoRequest req) {
        return despachoService.despachar(id, req);
    }
}

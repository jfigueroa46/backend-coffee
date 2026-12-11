package com.cafealtura.controller;

import com.cafealtura.dto.LoteResponse;
import com.cafealtura.dto.LogResponse;
import com.cafealtura.dto.ProductoResponse;
import com.cafealtura.dto.TransportadoraResponse;
import com.cafealtura.entity.Molienda;
import com.cafealtura.service.CatalogoService;
import com.cafealtura.service.LogService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Consultas de apoyo para el catálogo, el panel de administración y la pantalla del log. */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class CatalogoController {

    private final CatalogoService catalogoService;
    private final LogService logService;

    @GetMapping("/productos")
    public List<ProductoResponse> productos(@RequestParam(required = false) Molienda molienda) {
        return catalogoService.productos(molienda);
    }

    @GetMapping("/lotes")
    public List<LoteResponse> lotes() {
        return catalogoService.lotes();
    }

    @GetMapping("/transportadoras")
    public List<TransportadoraResponse> transportadoras() {
        return catalogoService.transportadoras();
    }

    @GetMapping("/log")
    public List<LogResponse> log() {
        return logService.ultimos();
    }
}

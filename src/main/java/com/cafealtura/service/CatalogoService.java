package com.cafealtura.service;

import com.cafealtura.dto.LoteResponse;
import com.cafealtura.dto.ProductoResponse;
import com.cafealtura.dto.TransportadoraResponse;
import com.cafealtura.entity.EstadoLote;
import com.cafealtura.entity.Molienda;
import com.cafealtura.repository.LoteRepository;
import com.cafealtura.repository.ProductoRepository;
import com.cafealtura.repository.TransportadoraRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Consultas de solo lectura: catálogo, lotes y transportadoras. */
@Service
@RequiredArgsConstructor
public class CatalogoService {

    private final ProductoRepository productoRepo;
    private final LoteRepository loteRepo;
    private final TransportadoraRepository transportadoraRepo;

    @Transactional(readOnly = true)
    public List<ProductoResponse> productos(Molienda molienda) {
        Map<Long, Integer> stock = new HashMap<>();
        for (Object[] fila : loteRepo.stockPorProducto(EstadoLote.DISPONIBLE)) {
            stock.put(((Number) fila[0]).longValue(), ((Number) fila[1]).intValue());
        }
        return productoRepo.listarActivos().stream()
                .filter(p -> molienda == null || p.getMolienda() == molienda)
                .map(p -> new ProductoResponse(p.getId(), p.getNombre(), p.getMolienda(),
                        p.getPresentacionG(), p.getPrecio(), stock.getOrDefault(p.getId(), 0)))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoteResponse> lotes() {
        return loteRepo.listarConProducto().stream()
                .map(l -> new LoteResponse(l.getId(), l.getCodigoLote(), l.getProducto().getNombre(),
                        l.getProducto().getMolienda(), l.getProducto().getPresentacionG(),
                        l.getFechaTostion(), l.getStock(), l.getEstado()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<TransportadoraResponse> transportadoras() {
        return transportadoraRepo.findAll().stream()
                .map(t -> new TransportadoraResponse(t.getId(), t.getNombre()))
                .toList();
    }
}

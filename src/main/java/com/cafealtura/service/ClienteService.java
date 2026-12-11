package com.cafealtura.service;

import com.cafealtura.dto.ClienteRequest;
import com.cafealtura.dto.ClienteResponse;
import com.cafealtura.dto.DireccionRequest;
import com.cafealtura.entity.Cliente;
import com.cafealtura.entity.Direccion;
import com.cafealtura.exception.NegocioException;
import com.cafealtura.repository.ClienteRepository;
import com.cafealtura.repository.DireccionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepo;
    private final DireccionRepository direccionRepo;
    private final LogService logService;

    /** T1: registrar cliente y su dirección principal. */
    @Transactional
    public ClienteResponse registrar(ClienteRequest req) {
        LogService.Registro reg = logService.alTerminar("T1");
        try {
            if (clienteRepo.existsByTipoDocAndNumDoc(req.tipoDoc(), req.numDoc())
                    || clienteRepo.existsByEmail(req.email())) {
                throw new NegocioException(409, "Ya existe un cliente con ese documento o ese correo");
            }

            Cliente cliente = new Cliente();
            cliente.setTipoCliente(req.tipoCliente());
            cliente.setTipoDoc(req.tipoDoc());
            cliente.setNumDoc(req.numDoc());
            cliente.setNombre(req.nombre());
            cliente.setEmail(req.email());
            cliente.setTelefono(req.telefono());
            clienteRepo.save(cliente);

            DireccionRequest d = req.direccion();
            Direccion direccion = new Direccion();
            direccion.setCliente(cliente);
            direccion.setDepartamento(d.departamento());
            direccion.setCiudad(d.ciudad());
            direccion.setDireccion(d.direccion());
            direccion.setBarrio(d.barrio());
            direccion.setEsPrincipal(true);
            direccionRepo.save(direccion);

            reg.exito("Cliente #" + cliente.getId() + " (" + cliente.getNombre() + ") registrado con su dirección");
            return new ClienteResponse(cliente.getId(), direccion.getId());
        } catch (RuntimeException e) {
            reg.fallo(e.getMessage());
            throw e;
        }
    }
}

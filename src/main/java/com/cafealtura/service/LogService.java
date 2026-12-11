package com.cafealtura.service;

import com.cafealtura.dto.LogResponse;
import com.cafealtura.entity.LogTransaccion;
import com.cafealtura.entity.ResultadoTx;
import com.cafealtura.repository.LogRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Log de transacciones. Cada fila se guarda en una transacción INDEPENDIENTE (REQUIRES_NEW),
 * así queda registrada aunque la transacción del pedido haga ROLLBACK.
 */
@Service
public class LogService {

    private final LogRepository logRepo;
    private final TransactionTemplate txNueva;

    public LogService(LogRepository logRepo, PlatformTransactionManager txManager) {
        this.logRepo = logRepo;
        this.txNueva = new TransactionTemplate(txManager);
        this.txNueva.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
    }

    /** Guarda una fila del log ya, en su propia transacción. */
    public void registrarDirecto(String codigoTx, Long idPedido, String descripcion, ResultadoTx resultado) {
        LogTransaccion fila = new LogTransaccion();
        fila.setCodigoTx(codigoTx);
        fila.setIdPedido(idPedido);
        fila.setDescripcion(recortar(descripcion));
        fila.setResultado(resultado);
        fila.setFecha(LocalDateTime.now());
        fila.setUsuarioApp("demo-web");
        txNueva.executeWithoutResult(status -> logRepo.save(fila));
    }

    /**
     * Se llama al inicio de un método @Transactional. Cuando Spring termina la transacción
     * (con COMMIT o con ROLLBACK) escribe en el log cómo terminó, con los datos del Registro.
     */
    public Registro alTerminar(String codigoTx) {
        Registro registro = new Registro(codigoTx);
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                boolean confirmada = status == STATUS_COMMITTED;
                String texto = confirmada
                        ? registro.descripcion
                        : "Revertida: " + (registro.motivoFallo != null ? registro.motivoFallo : "error al confirmar");
                registrarDirecto(registro.codigoTx, registro.idPedido, texto,
                        confirmada ? ResultadoTx.COMMIT : ResultadoTx.ROLLBACK);
            }
        });
        return registro;
    }

    @Transactional(readOnly = true)
    public List<LogResponse> ultimos() {
        return logRepo.findTop100ByOrderByIdDesc().stream()
                .map(l -> new LogResponse(l.getId(), l.getCodigoTx(), l.getIdPedido(),
                        l.getDescripcion(), l.getResultado(), l.getFecha()))
                .toList();
    }

    private static String recortar(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= 255 ? texto : texto.substring(0, 252) + "...";
    }

    /** Datos que el servicio va llenando mientras trabaja y que el log usa al terminar. */
    public static class Registro {
        private final String codigoTx;
        private Long idPedido;
        private String descripcion;
        private String motivoFallo;

        Registro(String codigoTx) {
            this.codigoTx = codigoTx;
        }

        public void pedido(Long idPedido) {
            this.idPedido = idPedido;
        }

        public void exito(String descripcion) {
            this.descripcion = descripcion;
        }

        public void fallo(String motivo) {
            this.motivoFallo = motivo;
        }
    }
}

package com.cafealtura.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "log_transaccion")
@Getter
@Setter
@NoArgsConstructor
public class LogTransaccion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_log")
    private Long id;

    @Column(name = "codigo_tx", nullable = false, length = 2)
    private String codigoTx;

    /** Sin llave foránea a propósito: el log debe guardarse aunque el pedido haga ROLLBACK. */
    @Column(name = "id_pedido")
    private Long idPedido;

    @Column(length = 255)
    private String descripcion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ResultadoTx resultado;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(name = "usuario_app", length = 40)
    private String usuarioApp;
}

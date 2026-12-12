package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Entity @Table(name = "pagos")
public class PagoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "pago_id") private Long id;
    @Column(name = "numero_comprobante", nullable = false, unique = true, length = 30) private String numeroComprobante;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_id", nullable = false) private UsuarioEntity usuario;
    @Column(name = "fecha_pago", nullable = false, updatable = false) private LocalDateTime fechaPago = LocalDateTime.now(java.time.ZoneId.of("America/Lima"));
    @Enumerated(EnumType.STRING) @Column(name = "metodo_pago", nullable = false, length = 15) private MetodoPago metodoPago;
    @Column(name = "monto_total", nullable = false, precision = 10, scale = 2) private BigDecimal montoTotal;
    @Column(name = "numero_operacion", length = 100) private String numeroOperacion;
    @Column(columnDefinition = "TEXT") private String observaciones;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_registro_id", nullable = false) private UsuarioEntity usuarioRegistro;
    public enum MetodoPago { EFECTIVO, TRANSFERENCIA, DEPOSITO, OTRO }
}

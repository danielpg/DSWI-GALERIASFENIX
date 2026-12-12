package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Entity @Table(name = "cargos")
public class CargoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "cargo_id") private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_id", nullable = false) private UsuarioEntity usuario;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "puesto_id", nullable = false) private PuestoEntity puesto;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "motivo_cobro_id", nullable = false) private MotivoCobroEntity motivoCobro;
    @Column(nullable = false, length = 250) private String descripcion;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal monto;
    @Column(name = "fecha_cargo", nullable = false, updatable = false) private LocalDateTime fechaCargo = LocalDateTime.now(java.time.ZoneId.of("America/Lima"));
    @Enumerated(EnumType.STRING) @Column(length = 9) private EstadoCargo estado = EstadoCargo.PENDIENTE;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_genero_id", nullable = false) private UsuarioEntity usuarioGenero;
    @Column(columnDefinition = "TEXT") private String observaciones;
    public enum EstadoCargo { PENDIENTE, PAGADO }
}

package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter @Setter @Entity @Table(name = "motivos_cobro")
public class MotivoCobroEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "motivo_cobro_id") private Long id;
    @Column(nullable = false, unique = true, length = 100) private String nombre;
    @Column(length = 250) private String descripcion;
    @Column(name = "precio_sugerido", nullable = false, precision = 10, scale = 2) private BigDecimal precioSugerido;
    @Enumerated(EnumType.STRING) @Column(length = 8) private EstadoMotivo estado = EstadoMotivo.ACTIVO;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_creacion_id", nullable = false) private UsuarioEntity usuarioCreacion;
    @Column(name = "fecha_creacion", nullable = false, updatable = false) private LocalDateTime fechaCreacion = LocalDateTime.now(java.time.ZoneId.of("America/Lima"));
    public enum EstadoMotivo { ACTIVO, INACTIVO }
}

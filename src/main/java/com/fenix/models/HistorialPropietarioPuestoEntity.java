package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @Entity @Table(name = "historial_propietarios_puesto")
public class HistorialPropietarioPuestoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "historial_id") private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "puesto_id", nullable = false) private PuestoEntity puesto;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_id", nullable = false) private UsuarioEntity usuario;
    @Column(name = "fecha_inicio", nullable = false) private LocalDateTime fechaInicio;
    @Column(name = "fecha_fin") private LocalDateTime fechaFin;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "usuario_registro_id", nullable = false) private UsuarioEntity usuarioRegistro;
    @Column(length = 250) private String observacion;
}

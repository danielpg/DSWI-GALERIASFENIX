package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;

@Getter @Setter @Entity @Table(name = "puestos")
public class PuestoEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "puesto_id") private Long id;
    @Column(nullable = false, unique = true, length = 10) private String codigo;
    @Column(length = 150) private String descripcion;
    @Column(length = 150) private String ubicacion;
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "usuario_id") private UsuarioEntity usuario;
    @Enumerated(EnumType.STRING) @Column(length = 11) private EstadoPuesto estado = EstadoPuesto.DESOCUPADO;
    @Column(name = "fecha_registro", nullable = false, updatable = false) private LocalDateTime fechaRegistro = LocalDateTime.now(java.time.ZoneId.of("America/Lima"));
    @Column(columnDefinition = "TEXT") private String observaciones;
    public enum EstadoPuesto { OCUPADO, DESOCUPADO }
}

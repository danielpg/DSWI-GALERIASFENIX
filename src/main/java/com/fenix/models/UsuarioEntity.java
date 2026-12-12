package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@Entity
@Table(name = "usuarios")
public class UsuarioEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "usuario_id")
    private Long id;

    private String nombres;
    private String apellidos;
    @Column(name = "tipo_documento")
    private String tipoDocumento;
    @Column(name = "numero_documento", unique = true)
    private String numeroDocumento;
    private String telefono;
    private String correo;
    private String direccion;
    @Column(name = "nombre_usuario", nullable = false, unique = true, length = 50)
    private String nombreUsuario;
    @Column(name = "password_hash", nullable = false, length = 255)
    private String passwordHash;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rol_id", nullable = false)
    private RolEntity rol;
    @Enumerated(EnumType.STRING)
    @Column(length = 7)
    private EstadoUsuario estado = EstadoUsuario.ACTIVO;
    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro = LocalDateTime.now(java.time.ZoneId.of("America/Lima"));
    @Column(name = "ultimo_acceso")
    private LocalDateTime ultimoAcceso;

    public enum EstadoUsuario { ACTIVO, INACTIVO }
}

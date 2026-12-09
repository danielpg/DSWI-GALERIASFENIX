package com.fenix.models;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    private Long id;
    @Size(max = 100) private String nombres;
    @Size(max = 100) private String apellidos;
    @Size(max = 20) private String tipoDocumento;
    @Size(max = 20) private String numeroDocumento;
    @Size(max = 20) private String telefono;
    @Email @Size(max = 120) private String correo;
    @Size(max = 200) private String direccion;
    @NotBlank @Size(max = 50) private String nombreUsuario;
    @NotBlank @Size(max = 255) private String passwordHash;
    @NotNull private Long rolId;
    private String rolNombre;
    private UsuarioEntity.EstadoUsuario estado;
    private LocalDateTime fechaRegistro;
    private LocalDateTime ultimoAcceso;
}

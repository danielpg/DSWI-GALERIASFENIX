package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UsuarioDTO {
    private Long usuarioId;
    private String nombres;
    private String apellidos;
    private String tipoDocumento;
    private String numeroDocumento;
    private String telefono;
    private String correo;
    private String direccion;
    private String nombreUsuario;
    private String rol;
    private UsuarioEntity.EstadoUsuario estado;
    private OffsetDateTime fechaRegistro;
}

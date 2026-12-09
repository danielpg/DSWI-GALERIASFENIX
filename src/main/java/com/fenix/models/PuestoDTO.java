package com.fenix.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PuestoDTO {
    private Long id;
    @NotBlank @Size(max = 10) private String codigo;
    @Size(max = 150) private String descripcion;
    @Size(max = 150) private String ubicacion;
    private Long usuarioId;
    private PuestoEntity.EstadoPuesto estado;
    private LocalDateTime fechaRegistro;
    private String observaciones;
}

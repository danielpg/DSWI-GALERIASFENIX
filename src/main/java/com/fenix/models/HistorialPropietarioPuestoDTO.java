package com.fenix.models;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class HistorialPropietarioPuestoDTO {
    private Long id;
    @NotNull private Long puestoId;
    @NotNull private Long usuarioId;
    @NotNull private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    @NotNull private Long usuarioRegistroId;
    @Size(max = 250) private String observacion;
}

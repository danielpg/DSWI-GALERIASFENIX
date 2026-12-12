package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistorialPropietarioPuestoDTO {
    private Long historialId;
    private Long puestoId;
    private String codigoPuesto;
    private Long usuarioId;
    private String propietario;
    private OffsetDateTime fechaInicio;
    private OffsetDateTime fechaFin;
    private String observacion;
}

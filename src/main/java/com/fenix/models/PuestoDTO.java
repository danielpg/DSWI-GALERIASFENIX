package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PuestoDTO {
    private Long puestoId;
    private String codigo;
    private String descripcion;
    private String ubicacion;
    private Long usuarioId;
    private String propietario;
    private PuestoEntity.EstadoPuesto estado;
    private OffsetDateTime fechaRegistro;
    private String observaciones;
}

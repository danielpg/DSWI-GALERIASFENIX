package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CargoDTO {
    private Long cargoId;
    private Long usuarioId;
    private String propietario;
    private Long puestoId;
    private String codigoPuesto;
    private Long motivoCobroId;
    private String motivo;
    private String descripcion;
    private BigDecimal monto;
    private OffsetDateTime fechaCargo;
    private CargoEntity.EstadoCargo estado;
}

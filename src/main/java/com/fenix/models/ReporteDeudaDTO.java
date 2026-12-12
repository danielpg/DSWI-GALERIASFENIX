package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteDeudaDTO {
    private Long usuarioId;
    private String propietario;
    private long cantidadCargosPendientes;
    private BigDecimal totalPendiente;
    private List<CargoDTO> cargos;
}

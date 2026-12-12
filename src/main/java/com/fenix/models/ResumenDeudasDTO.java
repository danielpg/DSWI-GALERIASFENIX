package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ResumenDeudasDTO {
    private long cantidadCargosPendientes;
    private BigDecimal totalPendiente;
    private long cantidadCargosPagados;
    private BigDecimal totalPagado;
}

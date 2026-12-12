package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReporteCajaDTO {
    private LocalDate fecha;
    private long cantidadPagos;
    private BigDecimal totalRecaudado;
    private BigDecimal efectivo;
    private BigDecimal transferencia;
    private BigDecimal deposito;
    private BigDecimal otros;
    private List<PagoDTO> pagos;
}

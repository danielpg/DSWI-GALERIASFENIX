package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoDetalleDTO {
    private Long pagoDetalleId;
    private Long cargoId;
    private String codigoPuesto;
    private String descripcionCargo;
    private BigDecimal montoPagado;
}

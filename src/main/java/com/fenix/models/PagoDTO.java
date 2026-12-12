package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoDTO {
    private Long pagoId;
    private String numeroComprobante;
    private Long usuarioId;
    private String propietario;
    private OffsetDateTime fechaPago;
    private PagoEntity.MetodoPago metodoPago;
    private BigDecimal montoTotal;
    private String numeroOperacion;
    private List<PagoDetalleDTO> detalles;
}

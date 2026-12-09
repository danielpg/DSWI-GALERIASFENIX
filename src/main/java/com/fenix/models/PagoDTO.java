package com.fenix.models;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PagoDTO {
    private Long id;
    @NotBlank @Size(max = 30) private String numeroComprobante;
    @NotNull private Long usuarioId;
    private LocalDateTime fechaPago;
    @NotNull private PagoEntity.MetodoPago metodoPago;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) private BigDecimal montoTotal;
    @Size(max = 100) private String numeroOperacion;
    private String observaciones;
    @NotNull private Long usuarioRegistroId;
}

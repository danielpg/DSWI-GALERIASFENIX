package com.fenix.models;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PagoDetalleDTO {
    private Long id;
    @NotNull private Long pagoId;
    @NotNull private Long cargoId;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) private BigDecimal montoPagado;
}

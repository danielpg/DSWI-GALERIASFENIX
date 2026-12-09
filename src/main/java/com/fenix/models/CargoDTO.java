package com.fenix.models;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class CargoDTO {
    private Long id;
    @NotNull private Long usuarioId;
    @NotNull private Long puestoId;
    @NotNull private Long motivoCobroId;
    @NotBlank @Size(max = 250) private String descripcion;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) private BigDecimal monto;
    private LocalDateTime fechaCargo;
    private CargoEntity.EstadoCargo estado;
    @NotNull private Long usuarioGeneroId;
    private String observaciones;
}

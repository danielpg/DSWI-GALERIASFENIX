package com.fenix.models;

import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class MotivoCobroDTO {
    private Long id;
    @NotBlank @Size(max = 100) private String nombre;
    @Size(max = 250) private String descripcion;
    @NotNull @DecimalMin(value = "0.01") @Digits(integer = 8, fraction = 2) private BigDecimal precioSugerido;
    private MotivoCobroEntity.EstadoMotivo estado;
    @NotNull private Long usuarioCreacionId;
    private LocalDateTime fechaCreacion;
}

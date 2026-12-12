package com.fenix.models;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MotivoCobroDTO {
    private Long motivoCobroId;
    private String nombre;
    private String descripcion;
    private BigDecimal precioSugerido;
    private MotivoCobroEntity.EstadoMotivo estado;
}

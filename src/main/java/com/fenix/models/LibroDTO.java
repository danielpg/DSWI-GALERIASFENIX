package com.fenix.models;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Length;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LibroDTO {
    private Long id;
    @NotNull(message = "No debe ser nulo")
    @NotEmpty(message = "No debe estar vacio")
    @NotBlank(message = "No debe ser blanco")
    @Length(min = 10, message = "Longitud minima 10")
    private String nombre;
    private String autor;
    private String editorial;
}

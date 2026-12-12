package com.fenix.models;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public final class SolicitudesDTO {
    private SolicitudesDTO() {}
    public record UsuarioCreate(@Size(max=100) String nombres, @Size(max=100) String apellidos,
        @Size(max=20) String tipoDocumento, @Size(max=20) String numeroDocumento,
        @Size(max=20) String telefono, @Email @Size(max=120) String correo,
        @Size(max=200) String direccion, @NotBlank @Size(max=50) String nombreUsuario,
        @NotBlank @Size(max=72) String password, @NotNull @Positive Long rolId) {}
    public record UsuarioUpdate(@Size(max=100) String nombres, @Size(max=100) String apellidos,
        @Size(max=20) String tipoDocumento, @Size(max=20) String numeroDocumento,
        @Size(max=20) String telefono, @Email @Size(max=120) String correo, @Size(max=200) String direccion) {}
    public record EstadoUsuario(@NotNull UsuarioEntity.EstadoUsuario estado) {}
    public record PuestoCreate(@NotBlank @Size(max=10) String codigo, @Size(max=150) String descripcion,
        @Size(max=150) String ubicacion) {}
    public record PuestoUpdate(@Size(max=150) String descripcion, @Size(max=150) String ubicacion,
        @Size(max=10000) String observaciones) {}
    public record Asignacion(@NotNull @Positive Long usuarioId, @Size(max=250) String observacion) {}
    public record Cambio(@NotNull @Positive Long nuevoUsuarioId, @Size(max=250) String observacion) {}
    public record Desocupacion(@Size(max=250) String observacion) {}
    public record MotivoCreate(@NotBlank @Size(max=100) String nombre, @Size(max=250) String descripcion,
        @NotNull @DecimalMin("0.01") @Digits(integer=8, fraction=2) BigDecimal precioSugerido) {}
    public record EstadoMotivo(@NotNull MotivoCobroEntity.EstadoMotivo estado) {}
    public record CargoCreate(@NotNull @Positive Long puestoId, @NotNull @Positive Long motivoCobroId,
        @Size(max=250) String descripcion, @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal monto,
        @Size(max=10000) String observaciones) {}
    public record CargoMasivoCreate(@NotEmpty List<@NotNull @Positive Long> puestoIds,
        @NotNull @Positive Long motivoCobroId, @Size(max=250) String descripcion,
        @NotNull @DecimalMin("0.01") @Digits(integer=8,fraction=2) BigDecimal monto, @Size(max=10000) String observaciones) {}
    public record EstadoCargo(@NotNull CargoEntity.EstadoCargo estado) {}
    public record PagoCreate(@NotNull @Positive Long usuarioId, @NotNull PagoEntity.MetodoPago metodoPago,
        @Size(max=100) String numeroOperacion, @Size(max=10000) String observaciones,
        @NotEmpty List<@NotNull @Positive Long> cargoIds) {}
}

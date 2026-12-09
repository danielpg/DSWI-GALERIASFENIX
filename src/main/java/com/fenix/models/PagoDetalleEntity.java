package com.fenix.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import java.math.BigDecimal;

@Getter @Setter @Entity @Table(name = "pago_detalles", uniqueConstraints = @UniqueConstraint(name = "uq_detalle_cargo", columnNames = "cargo_id"))
public class PagoDetalleEntity {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) @Column(name = "pago_detalle_id") private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "pago_id", nullable = false) private PagoEntity pago;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "cargo_id", nullable = false, unique = true) private CargoEntity cargo;
    @Column(name = "monto_pagado", nullable = false, precision = 10, scale = 2) private BigDecimal montoPagado;
}

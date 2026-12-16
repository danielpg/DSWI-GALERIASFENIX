package com.fenix.controllers;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import com.fenix.services.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.List;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/reportes")
@RequiredArgsConstructor
public class ReporteController {
    private final IReporteService reportes;

    @GetMapping("/caja-diaria")
    public ResponseEntity<ReporteCajaDTO> caja(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fecha) {
        return ResponseEntity.ok(reportes.cajaDiaria(fecha));
    }

    @GetMapping("/deudas-por-propietario")
    public ResponseEntity<List<ReporteDeudaDTO>> deudas(@RequestParam(required=false) Long usuarioId,@RequestParam(required=false) CargoEntity.EstadoCargo estado,@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int pageSize) {
        return ResponseEntity.ok(reportes.deudas(usuarioId,estado,page,pageSize));
    }
}

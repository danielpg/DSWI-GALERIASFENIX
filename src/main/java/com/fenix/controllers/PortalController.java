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
@RequestMapping("/api/v1/portal")
@RequiredArgsConstructor
public class PortalController {
    private final IPuestoService puestos;
    private final ICargoService cargos;
    private final IPagoService pagos;

    @GetMapping("/mis-puestos")
    public ResponseEntity<List<PuestoDTO>> puestos() {
        return ResponseEntity.ok(puestos.misPuestos());
    }

    @GetMapping("/mis-cargos")
    public ResponseEntity<List<CargoDTO>> cargos(@RequestParam(required=false) CargoEntity.EstadoCargo estado) {
        return ResponseEntity.ok(cargos.misCargos(estado));
    }

    @GetMapping("/mis-pagos")
    public ResponseEntity<List<PagoDTO>> pagos(@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int pageSize) {
        return ResponseEntity.ok(pagos.misPagos(page,pageSize));
    }

    @GetMapping("/mis-deudas/resumen")
    public ResponseEntity<ResumenDeudasDTO> resumen() {
        return ResponseEntity.ok(cargos.resumen());
    }
}

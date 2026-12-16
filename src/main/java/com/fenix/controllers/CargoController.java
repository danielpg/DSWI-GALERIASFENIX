package com.fenix.controllers;

import com.fenix.configuration.RecursoModelAssembler;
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
@RequestMapping("/api/v1/cargos")
@RequiredArgsConstructor
public class CargoController {
    private final RecursoModelAssembler enlaces;
    private final ICargoService cargos;

    @GetMapping
    public ResponseEntity<PaginaDTO<CargoDTO>> listar(@RequestParam(required=false) Long usuarioId,@RequestParam(required=false) Long puestoId,
        @RequestParam(required=false) CargoEntity.EstadoCargo estado,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaHasta,@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int pageSize) {
        return ResponseEntity.ok(cargos.listar(usuarioId,puestoId,estado,fechaDesde,fechaHasta,page,pageSize));
    }

    @PostMapping
    public ResponseEntity<CargoDTO> crear(@Valid @RequestBody CargoCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cargos.crear(req));
    }

    @PostMapping("/generacion-masiva")
    public ResponseEntity<List<CargoDTO>> masivo(@Valid @RequestBody CargoMasivoCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(cargos.crearMasivo(req));
    }

    @GetMapping("/{cargoId}")
    public ResponseEntity<CargoDTO> obtener(@PathVariable Long cargoId) {
        return enlaces.respuesta(cargos.obtener(cargoId),"/api/v1/cargos/"+cargoId);
    }

    @PatchMapping("/{cargoId}/estado")
    public ResponseEntity<Void> estado(@PathVariable Long cargoId,@Valid @RequestBody EstadoCargo req) {
        cargos.estado(cargoId,req.estado()); return ResponseEntity.ok().build();
    }
}

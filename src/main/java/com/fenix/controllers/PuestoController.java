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
@RequestMapping("/api/v1/puestos")
@RequiredArgsConstructor
public class PuestoController {
    private final RecursoModelAssembler enlaces;
    private final IPuestoService puestos;

    @GetMapping
    public ResponseEntity<PaginaDTO<PuestoDTO>> listar(@RequestParam(required=false) PuestoEntity.EstadoPuesto estado,@RequestParam(required=false) Long usuarioId,@RequestParam(required=false) String codigo,@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int pageSize) {
        return ResponseEntity.ok(puestos.listar(estado,usuarioId,codigo,page,pageSize));
    }

    @PostMapping
    public ResponseEntity<PuestoDTO> crear(@Valid @RequestBody PuestoCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(puestos.crear(req));
    }

    @GetMapping("/{puestoId}")
    public ResponseEntity<PuestoDTO> obtener(@PathVariable Long puestoId) {
        return enlaces.respuesta(puestos.obtener(puestoId),"/api/v1/puestos/"+puestoId);
    }

    @PutMapping("/{puestoId}")
    public ResponseEntity<PuestoDTO> actualizar(@PathVariable Long puestoId,@Valid @RequestBody PuestoUpdate req) {
        return ResponseEntity.ok(puestos.actualizar(puestoId,req));
    }

    @PostMapping("/{puestoId}/asignar")
    public ResponseEntity<Void> asignar(@PathVariable Long puestoId,@Valid @RequestBody Asignacion req) {
        puestos.asignar(puestoId,req.usuarioId(),req.observacion(),false); return ResponseEntity.ok().build();
    }

    @PostMapping("/{puestoId}/cambiar-propietario")
    public ResponseEntity<Void> cambiar(@PathVariable Long puestoId,@Valid @RequestBody Cambio req) {
        puestos.asignar(puestoId,req.nuevoUsuarioId(),req.observacion(),true); return ResponseEntity.ok().build();
    }

    @PostMapping("/{puestoId}/desocupar")
    public ResponseEntity<Void> desocupar(@PathVariable Long puestoId,@Valid @RequestBody(required=false) Desocupacion req) {
        puestos.desocupar(puestoId,req==null?null:req.observacion()); return ResponseEntity.ok().build();
    }

    @GetMapping("/{puestoId}/historial")
    public ResponseEntity<List<HistorialPropietarioPuestoDTO>> historial(@PathVariable Long puestoId) {
        return ResponseEntity.ok(puestos.historialPuesto(puestoId));
    }
}

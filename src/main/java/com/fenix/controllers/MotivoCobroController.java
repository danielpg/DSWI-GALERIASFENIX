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
@RequestMapping("/api/v1/motivos-cobro")
@RequiredArgsConstructor
public class MotivoCobroController {
    private final RecursoModelAssembler enlaces;
    private final IMotivoCobroService motivos;

    @GetMapping
    public ResponseEntity<List<MotivoCobroDTO>> listar(@RequestParam(required=false) MotivoCobroEntity.EstadoMotivo estado) {
        return ResponseEntity.ok(motivos.listar(estado));
    }

    @PostMapping
    public ResponseEntity<MotivoCobroDTO> crear(@Valid @RequestBody MotivoCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(motivos.crear(req));
    }

    @GetMapping("/{motivoId}")
    public ResponseEntity<MotivoCobroDTO> obtener(@PathVariable Long motivoId) {
        return enlaces.respuesta(motivos.obtener(motivoId),"/api/v1/motivos-cobro/"+motivoId);
    }

    @PutMapping("/{motivoId}")
    public ResponseEntity<MotivoCobroDTO> actualizar(@PathVariable Long motivoId,@Valid @RequestBody MotivoCreate req) {
        return ResponseEntity.ok(motivos.actualizar(motivoId,req));
    }

    @PatchMapping("/{motivoId}/estado")
    public ResponseEntity<Void> estado(@PathVariable Long motivoId,@Valid @RequestBody EstadoMotivo req) {
        motivos.estado(motivoId,req.estado()); return ResponseEntity.ok().build();
    }
}

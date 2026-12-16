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
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final RecursoModelAssembler enlaces;
    private final IUsuarioService usuarios;
    private final IPuestoService puestos;

    @GetMapping
    public ResponseEntity<PaginaDTO<UsuarioDTO>> listar(@RequestParam(required=false) UsuarioEntity.EstadoUsuario estado,@RequestParam(required=false) Long rolId,@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int pageSize) {
        return ResponseEntity.ok(usuarios.listar(estado,rolId,page,pageSize));
    }

    @PostMapping
    public ResponseEntity<UsuarioDTO> crear(@Valid @RequestBody UsuarioCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(usuarios.crear(req));
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<UsuarioDTO> obtener(@PathVariable Long usuarioId) {
        return enlaces.respuesta(usuarios.obtener(usuarioId),"/api/v1/usuarios/"+usuarioId);
    }

    @PutMapping("/{usuarioId}")
    public ResponseEntity<UsuarioDTO> actualizar(@PathVariable Long usuarioId,@Valid @RequestBody UsuarioUpdate req) {
        return ResponseEntity.ok(usuarios.actualizar(usuarioId,req));
    }

    @PatchMapping("/{usuarioId}/estado")
    public ResponseEntity<Void> estado(@PathVariable Long usuarioId,@Valid @RequestBody EstadoUsuario req) {
        usuarios.estado(usuarioId,req.estado()); return ResponseEntity.ok().build();
    }

    @GetMapping("/{usuarioId}/historial-puestos")
    public ResponseEntity<List<HistorialPropietarioPuestoDTO>> historial(@PathVariable Long usuarioId) {
        return ResponseEntity.ok(puestos.historialUsuario(usuarioId));
    }
}

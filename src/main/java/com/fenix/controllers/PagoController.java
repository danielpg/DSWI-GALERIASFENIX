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
@RequestMapping("/api/v1/pagos")
@RequiredArgsConstructor
public class PagoController {
    private final RecursoModelAssembler enlaces;
    private final IPagoService pagos;

    @GetMapping
    public ResponseEntity<PaginaDTO<PagoDTO>> listar(@RequestParam(required=false) Long usuarioId,@RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaDesde,
        @RequestParam(required=false) @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate fechaHasta,@RequestParam(defaultValue="1") int page, @RequestParam(defaultValue="20") int pageSize) {
        return ResponseEntity.ok(pagos.listar(usuarioId,fechaDesde,fechaHasta,page,pageSize));
    }

    @PostMapping
    public ResponseEntity<PagoDTO> registrar(@Valid @RequestBody PagoCreate req) {
        return ResponseEntity.status(HttpStatus.CREATED).body(pagos.registrar(req));
    }

    @GetMapping("/{pagoId}")
    public ResponseEntity<PagoDTO> obtener(@PathVariable Long pagoId) {
        return enlaces.respuesta(pagos.obtener(pagoId),"/api/v1/pagos/"+pagoId);
    }

    @GetMapping(value="/{pagoId}/comprobante",produces="text/html;charset=UTF-8")
    public ResponseEntity<String> comprobante(@PathVariable Long pagoId) {
        return ResponseEntity.ok().header("Content-Security-Policy","default-src 'none'; frame-ancestors 'none'").body(pagos.comprobante(pagoId));
    }
}

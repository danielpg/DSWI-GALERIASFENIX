package com.fenix.controllers;

import com.fenix.configuration.security.JwtService;
import com.fenix.models.*;
import com.fenix.services.IUsuarioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.security.Principal;
import org.springframework.http.*;
import org.springframework.security.authentication.*;
import org.springframework.web.bind.annotation.*;

@RestController
@CrossOrigin
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final IUsuarioService usuarios;
    private final JwtService jwt;

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginDTO dto) {
        var auth = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken.unauthenticated(dto.getNombreUsuario(),dto.getPassword()));
        return ResponseEntity.ok(new AuthResponse(jwt.generar(auth.getName()), "Bearer", JwtService.DURACION, usuarios.registrarAcceso(auth.getName())));
    }
    @GetMapping("/me")
    public ResponseEntity<UsuarioDTO> me(Principal principal) {
        return ResponseEntity.ok(usuarios.perfil(principal.getName()));
    }
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestHeader(HttpHeaders.AUTHORIZATION) String header) {
        jwt.revocar(header.substring(7));
        return ResponseEntity.ok().build();
    }
}

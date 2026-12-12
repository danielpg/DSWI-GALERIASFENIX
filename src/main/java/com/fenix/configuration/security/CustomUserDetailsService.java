package com.fenix.configuration.security;

import com.fenix.models.UsuarioEntity;
import com.fenix.repositories.IUsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {
    private final IUsuarioRepository usuarios;

    @Override
    public UserDetails loadUserByUsername(String username) {
        var usuario = usuarios.findByNombreUsuario(username)
            .orElseThrow(() -> new UsernameNotFoundException("Usuario no encontrado."));
        return User.withUsername(usuario.getNombreUsuario())
            .password(usuario.getPasswordHash())
            .roles(usuario.getRol().getNombre())
            .disabled(usuario.getEstado() != UsuarioEntity.EstadoUsuario.ACTIVO)
            .build();
    }
}

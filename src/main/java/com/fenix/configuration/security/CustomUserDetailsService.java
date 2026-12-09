package com.fenix.configuration.security;

import com.fenix.models.UsuarioDTO;
import com.fenix.models.UsuarioEntity;
import com.fenix.repositories.IUsuarioRepository;
import com.fenix.repositories.IRolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService
        implements UserDetailsService {

    private final IUsuarioRepository usuarioRepository;
    private final IRolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final ObjectMapper objectMapper;

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        var usuario = usuarioRepository.findByNombreUsuario(username)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Usuario no encontrado: " + username
                        )
                );

        return User.builder()
                .username(usuario.getNombreUsuario())
                .password(usuario.getPasswordHash())
                .roles(usuario.getRol().getNombre())
                .build();
    }

    public UsuarioDTO registrar(UsuarioDTO usuario) {
        var entity = objectMapper.convertValue(usuario, UsuarioEntity.class);
        entity.setRol(rolRepository.findById(usuario.getRolId())
                .orElseThrow(() -> new IllegalArgumentException("Rol no encontrado: " + usuario.getRolId())));
        entity.setPasswordHash(passwordEncoder.encode(usuario.getPasswordHash()));
        var saved = usuarioRepository.save(entity);
        var result = objectMapper.convertValue(saved, UsuarioDTO.class);
        result.setRolId(saved.getRol().getId());
        result.setRolNombre(saved.getRol().getNombre());
        result.setPasswordHash(null);
        return result;
    }
}

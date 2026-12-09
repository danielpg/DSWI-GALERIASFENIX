package com.fenix.configuration.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticatorFilter extends OncePerRequestFilter {
    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        //Filtrar u obtener el encabezado
        String authHeader = request.getHeader("Authorization");

        //Verificar que el token cumpla las caracteristicas
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        //Recupero el jwt
        String jwt = authHeader.substring(7);

        //Recuperar la información del token
        String username;
        try {
            username = jwtService.extractUsername(jwt);
        } catch (Exception e) {
            filterChain.doFilter(request, response);
            return;
        }

        // Verificar si existe authenticacion para este usuario
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {

            //Recupero el usuario
            UserDetails userDetails = userDetailsService.loadUserByUsername(username);

            //Validamos el token
            if (jwtService.isTokenValid(jwt, userDetails)) {

                //Creamos el objeto de authenticacion
                var authentication = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities());

                authentication.setDetails(new WebAuthenticationDetailsSource()
                        .buildDetails(request));

                // Registramos dentro de SecuritySecurity
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        }

        //Continua con los filtros
        filterChain.doFilter(request, response);
    }
}

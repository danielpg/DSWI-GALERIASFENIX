package com.fenix.configuration;

import com.fenix.configuration.security.JwtAuthenticatorFilter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.*;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
    @Bean
    SecurityFilterChain filtro(HttpSecurity http, JwtAuthenticatorFilter jwt, @org.springframework.beans.factory.annotation.Qualifier("cors") CorsConfigurationSource configuracionCors) throws Exception {
        return http.csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(configuracionCors))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(errors -> errors
                .authenticationEntryPoint((req,res,e) -> error(res,401,"Autenticación requerida."))
                .accessDeniedHandler((req,res,e) -> error(res,403,"No tiene permiso para esta operación.")))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.POST,"/api/v1/auth/login").permitAll()
                .requestMatchers("/api/v1/auth/me","/api/v1/auth/logout").authenticated()
                .requestMatchers("/api/v1/portal/**").hasRole("PROPIETARIO")
                .requestMatchers(HttpMethod.POST,"/api/v1/pagos").hasAnyRole("ADMINISTRADOR","PROPIETARIO")
                .requestMatchers(HttpMethod.GET,"/api/v1/cargos","/api/v1/cargos/*","/api/v1/pagos","/api/v1/pagos/*","/api/v1/pagos/*/comprobante").hasAnyRole("ADMINISTRADOR","PROPIETARIO")
                .requestMatchers("/api/v1/usuarios/**","/api/v1/puestos/**","/api/v1/motivos-cobro/**",
                    "/api/v1/cargos/**","/api/v1/pagos/**","/api/v1/reportes/**").hasRole("ADMINISTRADOR")
                .anyRequest().denyAll())
            .addFilterBefore(jwt,UsernamePasswordAuthenticationFilter.class).build();
    }

    @Bean
    CorsConfigurationSource cors(@Value("${security.cors.origins}") String origins) {
        CorsConfiguration cors = new CorsConfiguration();
        cors.setAllowedOrigins(Arrays.stream(origins.split(",")).map(String::trim).filter(s -> !s.isEmpty()).toList());
        cors.setAllowedMethods(List.of("GET","POST","PUT","PATCH","OPTIONS"));
        cors.setAllowedHeaders(List.of("Authorization","Content-Type","Accept"));
        var source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/v1/**",cors);
        return source;
    }

    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    private static void error(jakarta.servlet.http.HttpServletResponse res, int status, String message) throws java.io.IOException {
        res.setStatus(status);
        res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"status\":"+status+",\"message\":\""+message+"\"}");
    }
}

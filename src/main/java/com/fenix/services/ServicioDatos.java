package com.fenix.services;

import com.fenix.models.*;
import com.fenix.repositories.IUsuarioRepository;
import java.time.*;
import java.util.Objects;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.server.ResponseStatusException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ServicioDatos {
    private final IUsuarioRepository usuarios;
    public static final ZoneId LIMA = ZoneId.of("America/Lima");

    public UsuarioEntity actor() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        return usuarios.findByNombreUsuario(autenticacion.getName())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED,"Usuario no autenticado."));
    }

    public Long propietarioVisible(Long solicitado) {
        var usuario = actor();
        if ("ADMINISTRADOR".equals(usuario.getRol().getNombre())) return solicitado;
        if (solicitado != null && !Objects.equals(solicitado, usuario.getId()))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,"No puede consultar información de otro propietario.");
        return usuario.getId();
    }

    public void comprobarPropietario(Long usuarioId) { propietarioVisible(usuarioId); }

    public UsuarioEntity usuario(Long id) {
        return usuarios.findById(id).orElseThrow(() -> noExiste("Usuario"));
    }

    public static ResponseStatusException noExiste(String objeto) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND,objeto+" no encontrado.");
    }
    public static ResponseStatusException conflicto(String mensaje) {
        return new ResponseStatusException(HttpStatus.CONFLICT,mensaje);
    }
    public static ResponseStatusException invalido(String mensaje) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST,mensaje);
    }

    public static Pageable pagina(int page,int size,String orden) {
        if (page < 1 || size < 1 || size > 100) throw invalido("page debe ser >= 1 y pageSize entre 1 y 100.");
        return PageRequest.of(page-1,size,Sort.by(orden));
    }
    public static void fechas(LocalDate desde,LocalDate hasta) {
        if (desde != null && hasta != null && desde.isAfter(hasta)) throw invalido("El rango de fechas es inválido.");
    }
    public static <T> Specification<T> iguales(String campo,Object valor) {
        return (r,q,b) -> valor == null ? null : b.equal(r.get(campo),valor);
    }
    public static <T> Specification<T> idAsociado(String campo,Long id) {
        return (r,q,b) -> id == null ? null : b.equal(r.get(campo).get("id"),id);
    }
    public static <T> Specification<T> rango(String campo,LocalDate desde,LocalDate hasta) {
        return (r,q,b) -> {
            if (desde == null && hasta == null) return null;
            if (desde == null) return b.lessThan(r.get(campo),hasta.plusDays(1).atStartOfDay());
            if (hasta == null) return b.greaterThanOrEqualTo(r.get(campo),desde.atStartOfDay());
            return b.and(b.greaterThanOrEqualTo(r.get(campo),desde.atStartOfDay()),
                b.lessThan(r.get(campo),hasta.plusDays(1).atStartOfDay()));
        };
    }
    public static OffsetDateTime externa(LocalDateTime t) {
        return t == null ? null : t.atZone(LIMA).toOffsetDateTime();
    }
    public static String nombre(UsuarioEntity u) {
        String nombre = (Objects.toString(u.getNombres(),"")+" "+Objects.toString(u.getApellidos(),"")).trim();
        return nombre.isBlank() ? u.getNombreUsuario() : nombre;
    }
    public static String limpio(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}

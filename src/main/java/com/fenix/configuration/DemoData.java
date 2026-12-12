package com.fenix.configuration;

import com.fenix.models.*;
import com.fenix.repositories.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.*;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import static com.fenix.services.ServicioDatos.LIMA;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoData implements ApplicationRunner {
    private final IRolRepository roles;
    private final IUsuarioRepository usuarios;
    private final IPuestoRepository puestos;
    private final IHistorialPropietarioPuestoRepository historial;
    private final IMotivoCobroRepository motivos;
    private final ICargoRepository cargos;
    private final IPagoRepository pagos;
    private final IPagoDetalleRepository detalles;
    private final PasswordEncoder encoder;

    @Override @Transactional
    public void run(ApplicationArguments args) {
        if (roles.count()!=0) return;
        var admin = usuario(rol("ADMINISTRADOR"),"admin","Administración","Fénix","FenixAdmin2026!");
        var rolSocio = rol("PROPIETARIO");
        var socio = usuario(rolSocio,"propietario","Elena","Quispe","FenixSocio2026!");
        var segundo = usuario(rolSocio,"socio2","Marco","Flores","FenixSocio2026!");
        var p1 = puesto("A001","Textiles","Primer piso",socio,admin);
        var p2 = puesto("A002","Accesorios","Primer piso",socio,admin);
        var p3 = puesto("B001","Alimentos","Segundo piso",segundo,admin);
        puesto("B002","Disponible","Segundo piso",null,admin);
        var mantenimiento = motivo("Mantenimiento","85.00",admin);
        var limpieza = motivo("Limpieza","25.50",admin);
        motivo("Seguridad","40.00",admin);
        cargo(p1,mantenimiento,admin);
        cargo(p2,limpieza,admin);
        cargo(p3,mantenimiento,admin);
        var cancelado = cargo(p1,limpieza,admin);

        var pago = new PagoEntity();
        pago.setUsuario(socio); pago.setUsuarioRegistro(admin); pago.setNumeroComprobante("GF-DEMO-000001");
        pago.setMetodoPago(PagoEntity.MetodoPago.EFECTIVO); pago.setMontoTotal(cancelado.getMonto());
        pagos.save(pago);
        var detalle = new PagoDetalleEntity();
        detalle.setPago(pago); detalle.setCargo(cancelado); detalle.setMontoPagado(cancelado.getMonto());
        detalles.save(detalle);
        cancelado.setEstado(CargoEntity.EstadoCargo.PAGADO);
    }

    private RolEntity rol(String nombre) {
        var r = new RolEntity();
        r.setNombre(nombre);
        return roles.save(r);
    }
    private UsuarioEntity usuario(RolEntity rol,String login,String nombres,String apellidos,String clave) {
        var u = new UsuarioEntity();
        u.setRol(rol); u.setNombreUsuario(login); u.setNombres(nombres); u.setApellidos(apellidos);
        u.setPasswordHash(encoder.encode(clave));
        return usuarios.save(u);
    }
    private PuestoEntity puesto(String codigo,String descripcion,String ubicacion,UsuarioEntity socio,UsuarioEntity admin) {
        var p = new PuestoEntity();
        p.setCodigo(codigo); p.setDescripcion(descripcion); p.setUbicacion(ubicacion);
        if (socio != null) {
            p.setEstado(PuestoEntity.EstadoPuesto.OCUPADO); p.setUsuario(socio);
        }
        puestos.save(p);
        if (socio != null) {
            var h = new HistorialPropietarioPuestoEntity();
            h.setFechaInicio(LocalDateTime.now(LIMA)); h.setPuesto(p); h.setUsuario(socio);
            h.setUsuarioRegistro(admin); h.setObservacion("Asignación inicial");
            historial.save(h);
        }
        return p;
    }
    private MotivoCobroEntity motivo(String nombre,String precio,UsuarioEntity admin) {
        var m = new MotivoCobroEntity();
        m.setNombre(nombre); m.setPrecioSugerido(new BigDecimal(precio)); m.setUsuarioCreacion(admin);
        return motivos.save(m);
    }
    private CargoEntity cargo(PuestoEntity puesto,MotivoCobroEntity motivo,UsuarioEntity admin) {
        var c = new CargoEntity();
        c.setPuesto(puesto); c.setUsuario(puesto.getUsuario()); c.setMotivoCobro(motivo); c.setUsuarioGenero(admin);
        c.setDescripcion(motivo.getNombre()); c.setMonto(motivo.getPrecioSugerido());
        return cargos.save(c);
    }
}

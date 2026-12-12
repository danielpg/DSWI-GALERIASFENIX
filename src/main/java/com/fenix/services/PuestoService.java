package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import com.fenix.repositories.*;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.fenix.services.ServicioDatos.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class PuestoService implements IPuestoService {
    private final IPuestoRepository puestos;
    private final IHistorialPropietarioPuestoRepository historiales;
    private final ServicioDatos datos;

    @Override
    public PaginaDTO<PuestoDTO> listar(PuestoEntity.EstadoPuesto estado,Long usuarioId,String codigo,int page,int size) {
        String filtro = limpio(codigo);
        Specification<PuestoEntity> porCodigo = (r,q,b) -> filtro == null ? null : b.like(b.lower(r.get("codigo")),
            "%"+filtro.toLowerCase(Locale.ROOT).replace("!","!!").replace("%","!%").replace("_","!_")+"%",'!');
        var spec = Specification.<PuestoEntity>allOf(List.of(iguales("estado",estado),idAsociado("usuario",usuarioId),porCodigo));
        return PaginaDTO.de(puestos.findAll(spec,pagina(page,size,"codigo")).map(this::dto));
    }

    @Override
    public PuestoDTO obtener(Long id) { return dto(uno(id)); }

    @Override @Transactional
    public PuestoDTO crear(PuestoCreate req) {
        String codigo = req.codigo().trim().toUpperCase(Locale.ROOT);
        if (puestos.existsByCodigoIgnoreCase(codigo)) throw conflicto("El código del puesto ya existe.");
        var p = new PuestoEntity();
        p.setCodigo(codigo); p.setDescripcion(limpio(req.descripcion())); p.setUbicacion(limpio(req.ubicacion()));
        return dto(puestos.save(p));
    }

    @Override @Transactional
    public PuestoDTO actualizar(Long id,PuestoUpdate req) {
        var p = puestos.bloquear(id).orElseThrow(() -> noExiste("Puesto"));
        p.setDescripcion(limpio(req.descripcion()));
        p.setUbicacion(limpio(req.ubicacion()));
        p.setObservaciones(limpio(req.observaciones()));
        return dto(p);
    }

    @Override @Transactional
    public void asignar(Long id,Long usuarioId,String observacion,boolean cambio) {
        var p = puestos.bloquear(id).orElseThrow(() -> noExiste("Puesto"));
        var anterior = p.getUsuario();
        if (cambio && anterior == null) throw conflicto("El puesto está desocupado. Use asignar.");
        if (!cambio && anterior != null) throw conflicto("El puesto ya está ocupado.");
        if (anterior != null && anterior.getId().equals(usuarioId)) throw conflicto("El puesto ya tiene este propietario.");
        var nuevo = datos.usuario(usuarioId);
        if (!"PROPIETARIO".equals(nuevo.getRol().getNombre()) || nuevo.getEstado()!=UsuarioEntity.EstadoUsuario.ACTIVO)
            throw invalido("Seleccione un propietario activo.");
        var ahora = LocalDateTime.now(LIMA);
        if (anterior != null) cerrar(id,ahora,null);
        var h = new HistorialPropietarioPuestoEntity();
        h.setPuesto(p); h.setUsuario(nuevo); h.setFechaInicio(ahora);
        h.setObservacion(limpio(observacion)); h.setUsuarioRegistro(datos.actor());
        historiales.save(h);
        p.setUsuario(nuevo); p.setEstado(PuestoEntity.EstadoPuesto.OCUPADO);
    }

    @Override @Transactional
    public void desocupar(Long id,String observacion) {
        var p = puestos.bloquear(id).orElseThrow(() -> noExiste("Puesto"));
        if (p.getUsuario() == null) return;
        cerrar(id,LocalDateTime.now(LIMA),observacion);
        p.setUsuario(null);
        p.setEstado(PuestoEntity.EstadoPuesto.DESOCUPADO);
    }
    @Override
    public List<HistorialPropietarioPuestoDTO> historialPuesto(Long id) {
        uno(id);
        return historiales.findByPuestoIdOrderByIdDesc(id).stream().map(this::historial).toList();
    }
    @Override
    public List<HistorialPropietarioPuestoDTO> historialUsuario(Long id) {
        datos.usuario(id);
        return historiales.findByUsuarioIdOrderByIdDesc(id).stream().map(this::historial).toList();
    }
    @Override
    public List<PuestoDTO> misPuestos() {
        return puestos.findByUsuarioIdOrderByCodigo(datos.actor().getId()).stream().map(this::dto).toList();
    }
    private void cerrar(Long id,LocalDateTime fecha,String nota) {
        historiales.findFirstByPuestoIdAndFechaFinIsNullOrderByIdDesc(id).ifPresent(h -> {
            h.setFechaFin(fecha);
            String cierre = limpio(nota);
            if (cierre != null) {
                String combinado = h.getObservacion() == null ? cierre : h.getObservacion()+" | Cierre: "+cierre;
                h.setObservacion(combinado.substring(0,Math.min(250,combinado.length())));
            }
        });
    }
    private PuestoEntity uno(Long id) { return puestos.findById(id).orElseThrow(() -> noExiste("Puesto")); }
    private PuestoDTO dto(PuestoEntity p) {
        var u = p.getUsuario();
        return new PuestoDTO(p.getId(),p.getCodigo(),p.getDescripcion(),p.getUbicacion(),u==null?null:u.getId(),
            u==null?null:nombre(u),p.getEstado(),externa(p.getFechaRegistro()),p.getObservaciones());
    }
    private HistorialPropietarioPuestoDTO historial(HistorialPropietarioPuestoEntity h) {
        return new HistorialPropietarioPuestoDTO(h.getId(),h.getPuesto().getId(),h.getPuesto().getCodigo(),h.getUsuario().getId(),
            nombre(h.getUsuario()),externa(h.getFechaInicio()),externa(h.getFechaFin()),h.getObservacion());
    }
}

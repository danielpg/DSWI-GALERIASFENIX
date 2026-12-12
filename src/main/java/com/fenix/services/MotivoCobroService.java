package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.MotivoCreate;
import com.fenix.repositories.IMotivoCobroRepository;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.fenix.services.ServicioDatos.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class MotivoCobroService implements IMotivoCobroService {
    private final IMotivoCobroRepository motivos;
    private final ServicioDatos datos;

    @Override
    public List<MotivoCobroDTO> listar(MotivoCobroEntity.EstadoMotivo estado) {
        var encontrados = estado == null ? motivos.findAllByOrderByNombre() : motivos.findByEstadoOrderByNombre(estado);
        return encontrados.stream().map(this::dto).toList();
    }
    @Override
    public MotivoCobroDTO obtener(Long id) { return dto(uno(id)); }

    @Override @Transactional
    public MotivoCobroDTO crear(MotivoCreate req) {
        String nombre = req.nombre().trim();
        if (motivos.existsByNombreIgnoreCase(nombre)) throw conflicto("El motivo ya existe.");
        var m = new MotivoCobroEntity();
        m.setUsuarioCreacion(datos.actor());
        cargar(m,req);
        return dto(motivos.save(m));
    }
    @Override @Transactional
    public MotivoCobroDTO actualizar(Long id,MotivoCreate req) {
        if (motivos.existsByNombreIgnoreCaseAndIdNot(req.nombre().trim(),id)) throw conflicto("El motivo ya existe.");
        var m = uno(id);
        cargar(m,req);
        return dto(m);
    }
    @Override @Transactional
    public void estado(Long id,MotivoCobroEntity.EstadoMotivo estado) { uno(id).setEstado(estado); }

    private MotivoCobroEntity uno(Long id) { return motivos.findById(id).orElseThrow(() -> noExiste("Motivo de cobro")); }
    private void cargar(MotivoCobroEntity m,MotivoCreate req) {
        m.setNombre(req.nombre().trim()); m.setDescripcion(limpio(req.descripcion())); m.setPrecioSugerido(req.precioSugerido());
    }
    private MotivoCobroDTO dto(MotivoCobroEntity m) {
        return new MotivoCobroDTO(m.getId(),m.getNombre(),m.getDescripcion(),m.getPrecioSugerido(),m.getEstado());
    }
}

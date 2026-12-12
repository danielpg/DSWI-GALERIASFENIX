package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.UsuarioCreate;
import com.fenix.models.SolicitudesDTO.UsuarioUpdate;
import com.fenix.repositories.*;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;
import static com.fenix.services.ServicioDatos.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class UsuarioService implements IUsuarioService {
    private final IUsuarioRepository usuarios;
    private final IRolRepository roles;
    private final PasswordEncoder encoder;
    private final ObjectMapper mapper;

    @Override
    public PaginaDTO<UsuarioDTO> listar(UsuarioEntity.EstadoUsuario estado,Long rolId,int page,int size) {
        var spec = Specification.<UsuarioEntity>allOf(List.of(iguales("estado",estado),idAsociado("rol",rolId)));
        return PaginaDTO.de(usuarios.findAll(spec,pagina(page,size,"id")).map(this::dto));
    }
    @Override
    public UsuarioDTO obtener(Long id) { return dto(uno(id)); }

    @Override @Transactional
    public UsuarioDTO crear(UsuarioCreate req) {
        String nombre = req.nombreUsuario().trim();
        if (usuarios.existsByNombreUsuarioIgnoreCase(nombre)) throw conflicto("El nombre de usuario ya existe.");
        if (req.password().getBytes(StandardCharsets.UTF_8).length > 72) throw invalido("La contraseña no puede superar 72 bytes.");
        var rol = roles.findById(req.rolId()).orElseThrow(() -> invalido("Rol inválido."));
        if (!List.of("ADMINISTRADOR","PROPIETARIO").contains(rol.getNombre())) throw invalido("Rol inválido.");
        var u = new UsuarioEntity();
        datos(u,new UsuarioUpdate(req.nombres(),req.apellidos(),req.tipoDocumento(),req.numeroDocumento(),req.telefono(),req.correo(),req.direccion()));
        u.setNombreUsuario(nombre);
        u.setPasswordHash(encoder.encode(req.password()));
        u.setRol(rol);
        return dto(usuarios.save(u));
    }
    @Override @Transactional
    public UsuarioDTO actualizar(Long id,UsuarioUpdate req) {
        var u = uno(id);
        datos(u,req);
        return dto(u);
    }
    @Override @Transactional
    public void estado(Long id,UsuarioEntity.EstadoUsuario estado) { uno(id).setEstado(estado); }

    @Override
    public UsuarioDTO perfil(String nombre) { return dto(porNombre(nombre)); }

    @Override @Transactional
    public UsuarioDTO registrarAcceso(String nombre) {
        var u = porNombre(nombre);
        u.setUltimoAcceso(LocalDateTime.now(LIMA));
        return dto(u);
    }

    private UsuarioEntity uno(Long id) { return usuarios.findById(id).orElseThrow(() -> noExiste("Usuario")); }
    private UsuarioEntity porNombre(String nombre) {
        return usuarios.findByNombreUsuario(nombre).orElseThrow(() -> noExiste("Usuario"));
    }

    private void datos(UsuarioEntity u,UsuarioUpdate req) {
        String doc = limpio(req.numeroDocumento());
        if (doc != null && (u.getId() == null ? usuarios.existsByNumeroDocumento(doc) : usuarios.existsByNumeroDocumentoAndIdNot(doc,u.getId())))
            throw conflicto("El número de documento ya existe.");
        u.setNombres(limpio(req.nombres())); u.setApellidos(limpio(req.apellidos()));
        u.setTipoDocumento(limpio(req.tipoDocumento())); u.setNumeroDocumento(doc);
        u.setTelefono(limpio(req.telefono())); u.setCorreo(limpio(req.correo())); u.setDireccion(limpio(req.direccion()));
    }
    private UsuarioDTO dto(UsuarioEntity u) {
        var d = mapper.convertValue(new UsuarioUpdate(u.getNombres(),u.getApellidos(),u.getTipoDocumento(),u.getNumeroDocumento(),u.getTelefono(),u.getCorreo(),u.getDireccion()), UsuarioDTO.class);
        d.setUsuarioId(u.getId()); d.setNombreUsuario(u.getNombreUsuario()); d.setEstado(u.getEstado());
        d.setRol(u.getRol().getNombre()); d.setFechaRegistro(externa(u.getFechaRegistro()));
        return d;
    }
}

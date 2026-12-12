package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import com.fenix.repositories.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.fenix.services.ServicioDatos.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class CargoService implements ICargoService {
    private final ICargoRepository cargos;
    private final IPuestoRepository puestos;
    private final IMotivoCobroRepository motivos;
    private final IPagoDetalleRepository detalles;
    private final ServicioDatos datos;

    @Override
    public PaginaDTO<CargoDTO> listar(Long usuarioId,Long puestoId,CargoEntity.EstadoCargo estado,LocalDate desde,LocalDate hasta,int page,int size) {
        fechas(desde,hasta);
        Long visible = datos.propietarioVisible(usuarioId);
        var spec = Specification.<CargoEntity>allOf(List.of(idAsociado("usuario",visible),idAsociado("puesto",puestoId),
            iguales("estado",estado),rango("fechaCargo",desde,hasta)));
        return PaginaDTO.de(cargos.findAll(spec,pagina(page,size,"id")).map(CargoService::dto));
    }
    @Override
    public CargoDTO obtener(Long id) {
        var cargo = cargos.findById(id).orElseThrow(() -> noExiste("Cargo"));
        datos.comprobarPropietario(cargo.getUsuario().getId());
        return dto(cargo);
    }

    @Override @Transactional
    public CargoDTO crear(CargoCreate req) {
        return crearMasivo(new CargoMasivoCreate(List.of(req.puestoId()),req.motivoCobroId(),req.descripcion(),req.monto(),req.observaciones())).getFirst();
    }
    @Override @Transactional
    public List<CargoDTO> crearMasivo(CargoMasivoCreate req) {
        if (new HashSet<>(req.puestoIds()).size()!=req.puestoIds().size()) throw invalido("No repita puestos en la solicitud.");
        var motivo = motivos.findById(req.motivoCobroId()).orElseThrow(() -> noExiste("Motivo de cobro"));
        if (motivo.getEstado()!=MotivoCobroEntity.EstadoMotivo.ACTIVO) throw conflicto("El motivo de cobro está inactivo.");
        var admin = datos.actor();
        var porId = new HashMap<Long,PuestoEntity>();
        for (Long id : req.puestoIds().stream().sorted().toList()) {
            var p = puestos.bloquear(id).orElseThrow(() -> noExiste("Puesto "+id));
            if (p.getUsuario()==null || p.getEstado()!=PuestoEntity.EstadoPuesto.OCUPADO) throw conflicto("El puesto "+p.getCodigo()+" está desocupado.");
            porId.put(id,p);
        }
        var creados = new ArrayList<CargoDTO>();
        for (Long id : req.puestoIds()) {
            var p = porId.get(id);
            var c = new CargoEntity();
            c.setUsuario(p.getUsuario()); c.setPuesto(p); c.setMotivoCobro(motivo); c.setMonto(req.monto());
            c.setDescripcion(Objects.requireNonNullElse(limpio(req.descripcion()),motivo.getNombre()));
            c.setObservaciones(limpio(req.observaciones())); c.setUsuarioGenero(admin);
            creados.add(dto(cargos.save(c)));
        }
        return creados;
    }
    @Override @Transactional
    public void estado(Long id,CargoEntity.EstadoCargo estado) {
        var c = cargos.bloquear(id).orElseThrow(() -> noExiste("Cargo"));
        if (c.getEstado() == estado) return;
        boolean tienePago = detalles.existsByCargoId(id);
        if (estado == CargoEntity.EstadoCargo.PAGADO && !tienePago)
            throw conflicto("Registre un pago completo para marcar el cargo como pagado.");
        if (estado == CargoEntity.EstadoCargo.PENDIENTE && tienePago)
            throw conflicto("El cargo tiene un pago registrado.");
        c.setEstado(estado);
    }
    @Override
    public List<CargoDTO> misCargos(CargoEntity.EstadoCargo estado) {
        var spec = Specification.<CargoEntity>allOf(List.of(idAsociado("usuario",datos.actor().getId()),iguales("estado",estado)));
        return cargos.findAll(spec,Sort.by(Sort.Direction.DESC,"id")).stream().map(CargoService::dto).toList();
    }
    @Override
    public ResumenDeudasDTO resumen() {
        var todos = misCargos(null);
        var pendientes = todos.stream().filter(c -> c.getEstado()==CargoEntity.EstadoCargo.PENDIENTE).toList();
        var pagados = todos.stream().filter(c -> c.getEstado()==CargoEntity.EstadoCargo.PAGADO).toList();
        return new ResumenDeudasDTO(pendientes.size(),suma(pendientes),pagados.size(),suma(pagados));
    }
    static BigDecimal suma(List<CargoDTO> cargos) {
        return cargos.stream().map(CargoDTO::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add);
    }
    static CargoDTO dto(CargoEntity c) {
        return new CargoDTO(c.getId(),c.getUsuario().getId(),nombre(c.getUsuario()),c.getPuesto().getId(),c.getPuesto().getCodigo(),
            c.getMotivoCobro().getId(),c.getMotivoCobro().getNombre(),c.getDescripcion(),c.getMonto(),externa(c.getFechaCargo()),c.getEstado());
    }
}

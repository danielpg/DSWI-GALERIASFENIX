package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.PagoCreate;
import com.fenix.repositories.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.util.HtmlUtils;
import static com.fenix.services.ServicioDatos.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class PagoService implements IPagoService {
    private final IPagoRepository pagos;
    private final IPagoDetalleRepository detalles;
    private final ICargoRepository cargos;
    private final ServicioDatos datos;

    @Override
    public PaginaDTO<PagoDTO> listar(Long propietario,LocalDate desde,LocalDate hasta,int page,int size) {
        fechas(desde,hasta);
        var spec = Specification.<PagoEntity>allOf(List.of(idAsociado("usuario",datos.propietarioVisible(propietario)),rango("fechaPago",desde,hasta)));
        var resultado = pagos.findAll(spec,pagina(page,size,"id"));
        return new PaginaDTO<>(representar(resultado.getContent()),resultado.getTotalElements(),page,size);
    }

    @Override
    public PagoDTO obtener(Long id) {
        var pago = pagos.findById(id).orElseThrow(() -> noExiste("Pago"));
        datos.comprobarPropietario(pago.getUsuario().getId());
        return dto(pago,detalles.findByPagoIdOrderById(id));
    }

    @Override @Transactional
    public PagoDTO registrar(PagoCreate req) {
        if (new HashSet<>(req.cargoIds()).size()!=req.cargoIds().size()) throw conflicto("No repita cargos en el pago.");
        var actor = datos.actor();
        boolean esPropietario = "PROPIETARIO".equals(actor.getRol().getNombre());
        if (esPropietario && !actor.getId().equals(req.usuarioId())) throw cargoNoAutorizado();
        boolean requiereOperacion = req.metodoPago()==PagoEntity.MetodoPago.TRANSFERENCIA || req.metodoPago()==PagoEntity.MetodoPago.DEPOSITO;
        if (esPropietario && !requiereOperacion) throw invalido("Registre una transferencia o un depósito.");
        String operacion = limpio(req.numeroOperacion());
        if (requiereOperacion && operacion==null)
            throw invalido("Ingrese el número de operación.");
        var usuario = esPropietario ? actor : datos.usuario(req.usuarioId());
        if (!"PROPIETARIO".equals(usuario.getRol().getNombre())) throw invalido("El pago debe corresponder a un propietario.");

        var seleccion = new ArrayList<CargoEntity>();
        for (Long id : req.cargoIds().stream().sorted().toList()) {
            var cargo = cargos.bloquear(id).orElseThrow(() -> esPropietario ? cargoNoAutorizado() : invalidCargo(id));
            if (esPropietario && !cargo.getUsuario().getId().equals(actor.getId())) throw cargoNoAutorizado();
            if (!cargo.getUsuario().getId().equals(usuario.getId())) throw conflicto("Todos los cargos deben pertenecer al mismo propietario.");
            if (cargo.getEstado()!=CargoEntity.EstadoCargo.PENDIENTE || detalles.existsByCargoId(id))
                throw conflicto("El cargo "+id+" ya está pagado.");
            seleccion.add(cargo);
        }

        BigDecimal total = seleccion.stream().map(CargoEntity::getMonto).reduce(BigDecimal.ZERO,BigDecimal::add);
        if (total.compareTo(new BigDecimal("99999999.99"))>0) throw invalido("El importe excede el máximo de un pago.");
        var pago = new PagoEntity();
        pago.setNumeroComprobante("GF-"+UUID.randomUUID().toString().replace("-","").substring(0,27).toUpperCase(Locale.ROOT));
        pago.setUsuario(usuario); pago.setMetodoPago(req.metodoPago()); pago.setNumeroOperacion(operacion);
        pago.setMontoTotal(total); pago.setObservaciones(limpio(req.observaciones())); pago.setUsuarioRegistro(actor);
        pagos.save(pago);
        var registrados = new ArrayList<PagoDetalleEntity>();
        for (CargoEntity c : seleccion) {
            var detalle = new PagoDetalleEntity();
            detalle.setPago(pago); detalle.setCargo(c); detalle.setMontoPagado(c.getMonto());
            registrados.add(detalles.save(detalle));
            c.setEstado(CargoEntity.EstadoCargo.PAGADO);
        }
        return dto(pago,registrados);
    }

    @Override
    public String comprobante(Long id) {
        var pago = obtener(id);
        String filas = pago.getDetalles().stream().map(d -> "<tr><td>"+html(d.getCodigoPuesto())+"</td><td>"+
            html(d.getDescripcionCargo())+"</td><td>S/ "+d.getMontoPagado().toPlainString()+"</td></tr>").collect(Collectors.joining());
        String fecha = pago.getFechaPago().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"));
        return """
            <article lang="es">
              <h2>Galerías Fénix | Comprobante de pago</h2>
              <p><strong>Número:</strong> %s</p>
              <p><strong>Propietario:</strong> %s</p>
              <p><strong>Fecha:</strong> %s</p>
              <p><strong>Método:</strong> %s</p>
              <p><strong>Operación:</strong> %s</p>
              <table>
                <thead><tr><th>Puesto</th><th>Cargo</th><th>Importe</th></tr></thead>
                <tbody>%s</tbody>
              </table>
              <p><strong>Total:</strong> S/ %s</p>
            </article>
            """.formatted(html(pago.getNumeroComprobante()),html(pago.getPropietario()),fecha,pago.getMetodoPago(),
                html(Objects.requireNonNullElse(pago.getNumeroOperacion(),"No aplica")),filas,pago.getMontoTotal().toPlainString());
    }
    @Override
    public List<PagoDTO> misPagos(int page,int size) { return listar(datos.actor().getId(),null,null,page,size).items(); }

    List<PagoDTO> representar(List<PagoEntity> lista) {
        if (lista.isEmpty()) return List.of();
        var agrupados = detalles.findByPagoIdInOrderById(lista.stream().map(PagoEntity::getId).toList()).stream()
            .collect(Collectors.groupingBy(d -> d.getPago().getId()));
        return lista.stream().map(p -> dto(p,agrupados.getOrDefault(p.getId(),List.of()))).toList();
    }
    private PagoDTO dto(PagoEntity p,List<PagoDetalleEntity> filas) {
        var items = filas.stream().map(d -> {
            var cargo = d.getCargo();
            return new PagoDetalleDTO(d.getId(),cargo.getId(),cargo.getPuesto().getCodigo(),cargo.getDescripcion(),d.getMontoPagado());
        }).toList();
        return new PagoDTO(p.getId(),p.getNumeroComprobante(),p.getUsuario().getId(),nombre(p.getUsuario()),externa(p.getFechaPago()),
            p.getMetodoPago(),p.getMontoTotal(),p.getNumeroOperacion(),items);
    }
    private static String html(String texto) { return HtmlUtils.htmlEscape(texto); }
    private static RuntimeException cargoNoAutorizado() {
        return new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN,"No puede registrar el pago de otro propietario o de un cargo no disponible.");
    }
    private static RuntimeException invalidCargo(Long id) { return invalido("No existe el cargo "+id+"."); }
}

package com.fenix.services;

import com.fenix.models.*;
import com.fenix.repositories.*;
import java.time.LocalDate;
import java.math.BigDecimal;
import java.util.*;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import static com.fenix.services.ServicioDatos.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
public class ReporteService implements IReporteService {
    private final IPagoRepository pagos;
    private final ICargoRepository cargos;
    private final PagoService servicioPagos;
    private final IUsuarioRepository usuarios;

    @Override
    public ReporteCajaDTO cajaDiaria(LocalDate fecha) {
        var cobros = pagos.findAll(ServicioDatos.<PagoEntity>rango("fechaPago",fecha,fecha),Sort.by("id"));
        var sumas = new EnumMap<PagoEntity.MetodoPago,BigDecimal>(PagoEntity.MetodoPago.class);
        for (var pago : cobros) sumas.merge(pago.getMetodoPago(),pago.getMontoTotal(),BigDecimal::add);
        var total = sumas.values().stream().reduce(BigDecimal.ZERO,BigDecimal::add);
        return new ReporteCajaDTO(fecha,cobros.size(),total,sumas.getOrDefault(PagoEntity.MetodoPago.EFECTIVO,BigDecimal.ZERO),
            sumas.getOrDefault(PagoEntity.MetodoPago.TRANSFERENCIA,BigDecimal.ZERO),
            sumas.getOrDefault(PagoEntity.MetodoPago.DEPOSITO,BigDecimal.ZERO),
            sumas.getOrDefault(PagoEntity.MetodoPago.OTRO,BigDecimal.ZERO),servicioPagos.representar(cobros));
    }

    @Override
    public List<ReporteDeudaDTO> deudas(Long usuario,CargoEntity.EstadoCargo estado,int page,int size) {
        final var filtro = estado == null ? CargoEntity.EstadoCargo.PENDIENTE : estado;
        Specification<UsuarioEntity> tieneCargos = (u,q,b) -> {
            var sq = q.subquery(Long.class);
            var c = sq.from(CargoEntity.class);
            sq.select(c.get("id")).where(b.equal(c.get("usuario").get("id"),u.get("id")),b.equal(c.get("estado"),filtro));
            return b.exists(sq);
        };
        var propietarios = usuarios.findAll(tieneCargos.and(iguales("id",usuario)),pagina(page,size,"id"));
        if (propietarios.isEmpty()) return List.of();
        var ids = propietarios.stream().map(UsuarioEntity::getId).toList();
        Specification<CargoEntity> porUsuario = (r,q,b) -> r.get("usuario").get("id").in(ids);
        var items = cargos.findAll(porUsuario.and(iguales("estado",filtro)),Sort.by("id")).stream()
            .map(CargoService::dto).collect(Collectors.groupingBy(CargoDTO::getUsuarioId));
        return propietarios.stream().map(u -> {
            var lista = items.getOrDefault(u.getId(),List.of());
            long pendientes = filtro == CargoEntity.EstadoCargo.PENDIENTE ? lista.size() : 0;
            var total = filtro == CargoEntity.EstadoCargo.PENDIENTE ? CargoService.suma(lista) : BigDecimal.ZERO;
            return new ReporteDeudaDTO(u.getId(),nombre(u),pendientes,total,lista);
        }).toList();
    }
}

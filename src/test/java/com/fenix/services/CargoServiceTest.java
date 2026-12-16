package com.fenix.services;

import com.fenix.models.CargoDTO;
import com.fenix.models.CargoEntity;
import com.fenix.models.MotivoCobroEntity;
import com.fenix.models.PuestoEntity;
import com.fenix.models.ResumenDeudasDTO;
import com.fenix.models.SolicitudesDTO.CargoMasivoCreate;
import com.fenix.repositories.ICargoRepository;
import com.fenix.repositories.IMotivoCobroRepository;
import com.fenix.repositories.IPagoDetalleRepository;
import com.fenix.repositories.IPuestoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)

class CargoServiceTest {

    @Mock
    private ICargoRepository iCargoRepository;

    @Mock
    private IPuestoRepository iPuestoRepository;

    @Mock
    private IMotivoCobroRepository iMotivoCobroRepository;

    @Mock
    private IPagoDetalleRepository iPagoDetalleRepository;

    @Mock
    private ServicioDatos datos;

    @InjectMocks
    private CargoService service;

    private CargoEntity cargo;
    private MotivoCobroEntity motivo;
    private PuestoEntity puesto;
    private com.fenix.models.UsuarioEntity usuario;

    @BeforeEach
    void setUp() {
        usuario = new com.fenix.models.UsuarioEntity();
        usuario.setId(2L);
        usuario.setNombreUsuario("socio");
        usuario.setNombres("Ana");
        usuario.setApellidos("Paz");

        puesto = new PuestoEntity();
        puesto.setId(3L);
        puesto.setCodigo("A03");

        motivo = new MotivoCobroEntity();
        motivo.setId(4L);
        motivo.setNombre("Luz");

        cargo = new CargoEntity();
        cargo.setId(5L);
        cargo.setUsuario(usuario);
        cargo.setPuesto(puesto);
        cargo.setMotivoCobro(motivo);
        cargo.setDescripcion("Luz");
        cargo.setMonto(new BigDecimal("12.50"));
        }

    @Test
    void listar_RetornaPagina() {
        when(datos.propietarioVisible(isNull())).thenReturn(null);
        when(iCargoRepository.findAll(any(Specification.class), any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(cargo)));

        var resultado = service.listar(null, null, null, null, null, 1, 20);

        assertEquals(1, resultado.items().size());
        assertEquals("Ana Paz", resultado.items().get(0).getPropietario());
        verify(iCargoRepository).findAll(any(Specification.class), any(Pageable.class));
        }

    @Test
    void listar_RangoInvalido() {
        var error = assertThrows(
        ResponseStatusException.class,
        () -> service.listar(
        null,
        null,
        null,
        LocalDate.now(),
        LocalDate.now().minusDays(1),
        1,
        20));

        assertEquals(HttpStatus.BAD_REQUEST, error.getStatusCode());
        verifyNoInteractions(iCargoRepository);
        }

    @Test
    void obtener_Existente() {
        when(iCargoRepository.findById(5L)).thenReturn(Optional.of(cargo));

        CargoDTO resultado = service.obtener(5L);

        assertEquals(new BigDecimal("12.50"), resultado.getMonto());
        org.mockito.Mockito.verify(datos).comprobarPropietario(2L);
        }

    @Test
    void obtener_Inexistente() {
        when(iCargoRepository.findById(8L)).thenReturn(Optional.empty());

        var error = assertThrows(ResponseStatusException.class, () -> service.obtener(8L));

        assertEquals(HttpStatus.NOT_FOUND, error.getStatusCode());
        }

    @Test
    void crearMasivo_PuestosOcupados() {
        PuestoEntity ocupado = new PuestoEntity();
        ocupado.setId(3L);
        ocupado.setCodigo("A03");
        ocupado.setUsuario(usuario);
        ocupado.setEstado(PuestoEntity.EstadoPuesto.OCUPADO);
        motivo.setEstado(MotivoCobroEntity.EstadoMotivo.ACTIVO);

        when(iMotivoCobroRepository.findById(4L)).thenReturn(Optional.of(motivo));
        when(datos.actor()).thenReturn(usuario);
        when(iPuestoRepository.bloquear(3L)).thenReturn(Optional.of(ocupado));
        when(iCargoRepository.save(any())).thenAnswer(invocation -> {
            CargoEntity guardado = invocation.getArgument(0);
            guardado.setId(5L);
            return guardado;
            });

        var resultado = service.crearMasivo(new CargoMasivoCreate(
        List.of(3L), 4L, "Luz", new BigDecimal("12.50"), null));

        assertEquals(1, resultado.size());
        verify(iCargoRepository).save(any(CargoEntity.class));
        }

    @Test
    void crearMasivo_PuestosDuplicados() {
        assertThrows(
        ResponseStatusException.class,
        () -> service.crearMasivo(
        new CargoMasivoCreate(List.of(3L, 3L), 4L, null, BigDecimal.ONE, null)));
        verifyNoInteractions(iMotivoCobroRepository);
        }

    @Test
    void estado_PagoSinDetalle() {
        when(iCargoRepository.bloquear(5L)).thenReturn(Optional.of(cargo));
        when(iPagoDetalleRepository.existsByCargoId(5L)).thenReturn(false);

        var error = assertThrows(
        ResponseStatusException.class,
        () -> service.estado(5L, CargoEntity.EstadoCargo.PAGADO));

        assertEquals(HttpStatus.CONFLICT, error.getStatusCode());
        }

    @Test
    void estado_MismoEstadoNoConsultaDetalle() {
        when(iCargoRepository.bloquear(5L)).thenReturn(Optional.of(cargo));

        service.estado(5L, CargoEntity.EstadoCargo.PENDIENTE);

        verifyNoInteractions(iPagoDetalleRepository);
        }

    @Test
    void misCargos_ListaVacia() {
        when(datos.actor()).thenReturn(usuario);
        when(iCargoRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

        assertTrue(service.misCargos(null).isEmpty());
        }

    @Test
    void resumen_SinCargos() {
        when(datos.actor()).thenReturn(usuario);
        when(iCargoRepository.findAll(any(Specification.class), any(Sort.class))).thenReturn(List.of());

        ResumenDeudasDTO resultado = service.resumen();

        assertEquals(0, resultado.getCantidadCargosPendientes());
        assertEquals(BigDecimal.ZERO, resultado.getTotalPendiente());
        }
    }

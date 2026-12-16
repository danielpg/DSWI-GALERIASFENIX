package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import com.fenix.repositories.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import tools.jackson.databind.ObjectMapper;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)

class PagoServiceTest {

    @Mock
    private IPagoRepository iPagoRepository;

    @Mock
    private IPagoDetalleRepository iPagoDetalleRepository;

    @Mock
    private ICargoRepository iCargoRepository;

    @Mock
    private ServicioDatos datos;

    @InjectMocks
    private PagoService service;

    @Test
    void listar_FechaInvalida() {
        assertEquals(HttpStatus.BAD_REQUEST,assertThrows(ResponseStatusException.class,()->service.listar(null,
        LocalDate.now(),LocalDate.now().minusDays(1),1,20)).getStatusCode());
        verifyNoInteractions(iPagoRepository);
        }

    @Test
    void obtener_NoExiste() {
        when(iPagoRepository.findById(9L))
        .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.obtener(9L));
        }

    @Test
    void registrar_CargosDuplicados() {
        assertEquals(HttpStatus.CONFLICT,assertThrows(ResponseStatusException.class,()->service.registrar(new PagoCreate(2L,
        PagoEntity.MetodoPago.EFECTIVO,null,null,List.of(1L,1L)))).getStatusCode());
        verifyNoInteractions(datos,iPagoRepository);
        }

    @Test
    void registrar_TransferenciaSinOperacion() {
        UsuarioEntity actor=new UsuarioEntity();
        RolEntity rol=new RolEntity();
        rol.setNombre("ADMINISTRADOR");
        actor.setRol(rol);
        when(datos.actor())
        .thenReturn(actor);
        assertEquals(HttpStatus.BAD_REQUEST,assertThrows(ResponseStatusException.class,()->service.registrar(new PagoCreate(2L,
        PagoEntity.MetodoPago.TRANSFERENCIA,null,null,List.of(1L)))).getStatusCode());
        }

    @Test
    void comprobante_PropagaNoEncontrado() {
        when(iPagoRepository.findById(1L))
        .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.comprobante(1L));
        }

    @Test
    void misPagos_UsaActor() {
        UsuarioEntity actor=new UsuarioEntity();
        actor.setId(2L);
        when(datos.actor())
        .thenReturn(actor);
        when(datos.propietarioVisible(2L))
        .thenReturn(2L);
        when(iPagoRepository.findAll(any(Specification.class),any(Pageable.class)))
        .thenReturn(Page.empty());
        assertTrue(service.misPagos(1,20).isEmpty());
        }
    }

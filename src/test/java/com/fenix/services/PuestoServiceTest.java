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

class PuestoServiceTest {

    @Mock
    private IPuestoRepository iPuestoRepository;

    @Mock
    private IHistorialPropietarioPuestoRepository iHistorialPropietarioPuestoRepository;

    @Mock
    private ServicioDatos datos;

    @InjectMocks
    private PuestoService service;
    PuestoEntity puesto;
    @BeforeEach
    void setUp() {
        puesto=new PuestoEntity();
        puesto.setId(1L);
        puesto.setCodigo("A01");
        }

    @Test
    void listar_RetornaResultados() {
        when(iPuestoRepository.findAll(any(Specification.class),any(Pageable.class)))
        .thenReturn(new PageImpl<>(List.of(puesto)));
        assertEquals("A01",service.listar(null,null,null,1,20).items().getFirst().getCodigo());
        }

    @Test
    void obtener_Existente() {
        when(iPuestoRepository.findById(1L))
        .thenReturn(Optional.of(puesto));
        assertEquals("A01",service.obtener(1L).getCodigo());
        }

    @Test
    void obtener_NoExiste() {
        when(iPuestoRepository.findById(2L))
        .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.obtener(2L));
        }

    @Test
    void crear_NormalizaCodigo() {
        when(iPuestoRepository.existsByCodigoIgnoreCase("A02"))
        .thenReturn(false);
        when(iPuestoRepository.save(any())).thenAnswer(i->i.getArgument(0));
        assertEquals("A02",service.crear(new PuestoCreate(" a02 ","x",null)).getCodigo());
        }

    @Test
    void crear_CodigoDuplicado() {
        when(iPuestoRepository.existsByCodigoIgnoreCase("A01"))
        .thenReturn(true);
        assertEquals(HttpStatus.CONFLICT,assertThrows(ResponseStatusException.class,()->service.crear(new PuestoCreate("A01",
        null,null))).getStatusCode());
        }

    @Test
    void actualizar_ActualizaCampos() {
        when(iPuestoRepository.bloquear(1L))
        .thenReturn(Optional.of(puesto));
        var r=service.actualizar(1L,new PuestoUpdate("Desc","Ubic","Nota"));
        assertEquals("Desc",r.getDescripcion());
        assertEquals("Nota",r.getObservaciones());
        }

    @Test
    void actualizar_NoExiste() {
        when(iPuestoRepository.bloquear(2L))
        .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.actualizar(2L,new PuestoUpdate(null,
        null,null)));
        }

    @Test
    void asignar_PuestoDesocupado() {
        UsuarioEntity actor=new UsuarioEntity();
        actor.setId(9L);
        UsuarioEntity socio=new UsuarioEntity();
        socio.setId(2L);
        socio.setEstado(UsuarioEntity.EstadoUsuario.ACTIVO);
        RolEntity rol=new RolEntity();
        rol.setNombre("PROPIETARIO");
        socio.setRol(rol);
        puesto.setEstado(PuestoEntity.EstadoPuesto.DESOCUPADO);
        when(iPuestoRepository.bloquear(1L))
        .thenReturn(Optional.of(puesto));
        when(datos.usuario(2L))
        .thenReturn(socio);
        when(datos.actor())
        .thenReturn(actor);
        service.asignar(1L,2L,null,false);
        assertEquals(socio,puesto.getUsuario());
        verify(iHistorialPropietarioPuestoRepository).save(any());
        }

    @Test
    void asignar_PuestoOcupadoEnModoAsignar() {
        UsuarioEntity socio=new UsuarioEntity();
        puesto.setUsuario(socio);
        when(iPuestoRepository.bloquear(1L))
        .thenReturn(Optional.of(puesto));
        assertEquals(HttpStatus.CONFLICT,assertThrows(ResponseStatusException.class,()->service.asignar(1L,
        2L,null,false)).getStatusCode());
        }

    @Test
    void desocupar_PuestoLibre() {
        when(iPuestoRepository.bloquear(1L))
        .thenReturn(Optional.of(puesto));
        service.desocupar(1L,null);
        assertEquals(PuestoEntity.EstadoPuesto.DESOCUPADO,puesto.getEstado());
        verifyNoInteractions(iHistorialPropietarioPuestoRepository);
        }

    @Test
    void historialPuesto_PuestoExistente() {
        when(iPuestoRepository.findById(1L))
        .thenReturn(Optional.of(puesto));
        when(iHistorialPropietarioPuestoRepository.findByPuestoIdOrderByIdDesc(1L))
        .thenReturn(List.of());
        assertTrue(service.historialPuesto(1L).isEmpty());
        }

    @Test
    void historialUsuario_UsuarioExistente() {
        when(datos.usuario(2L))
        .thenReturn(new UsuarioEntity());
        when(iHistorialPropietarioPuestoRepository.findByUsuarioIdOrderByIdDesc(2L))
        .thenReturn(List.of());
        assertTrue(service.historialUsuario(2L).isEmpty());
        }

    @Test
    void misPuestos_SinPuestos() {
        UsuarioEntity actor=new UsuarioEntity();
        actor.setId(2L);
        when(datos.actor())
        .thenReturn(actor);
        when(iPuestoRepository.findByUsuarioIdOrderByCodigo(2L))
        .thenReturn(List.of());
        assertTrue(service.misPuestos().isEmpty());
        }
    }

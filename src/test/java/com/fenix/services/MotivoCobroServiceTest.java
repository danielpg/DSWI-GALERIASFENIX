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

class MotivoCobroServiceTest {

    @Mock
    private IMotivoCobroRepository iMotivoCobroRepository;

    @Mock
    private ServicioDatos datos;

    @InjectMocks
    private MotivoCobroService service;
    MotivoCobroEntity motivo;
    @BeforeEach
    void setUp() {
        motivo=new MotivoCobroEntity();
        motivo.setId(1L);
        motivo.setNombre("Luz");
        motivo.setPrecioSugerido(new BigDecimal("10.00"));
        }

    @Test
    void listar_SinFiltro() {
        when(iMotivoCobroRepository.findAllByOrderByNombre())
        .thenReturn(List.of(motivo));
        assertEquals("Luz",service.listar(null).getFirst().getNombre());
        verify(iMotivoCobroRepository).findAllByOrderByNombre();
        }

    @Test
    void listar_ConFiltro() {
        when(iMotivoCobroRepository.findByEstadoOrderByNombre(MotivoCobroEntity.EstadoMotivo.ACTIVO))
        .thenReturn(List.of(motivo));
        assertEquals(1,service.listar(MotivoCobroEntity.EstadoMotivo.ACTIVO).size());
        }

    @Test
    void obtener_Existente() {
        when(iMotivoCobroRepository.findById(1L))
        .thenReturn(Optional.of(motivo));
        assertEquals(1L,service.obtener(1L).getMotivoCobroId());
        }

    @Test
    void obtener_NoExiste() {
        when(iMotivoCobroRepository.findById(2L))
        .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.obtener(2L));
        }

    @Test
    void crear_Exitoso() {
        UsuarioEntity actor=new UsuarioEntity();
        when(iMotivoCobroRepository.existsByNombreIgnoreCase("Luz"))
        .thenReturn(false);
        when(datos.actor())
        .thenReturn(actor);
        when(iMotivoCobroRepository.save(any())).thenAnswer(i->{
            MotivoCobroEntity m=i.getArgument(0);
            m.setId(1L);
            return m;
            }
        );
        var r=service.crear(new MotivoCreate(" Luz ",null,new BigDecimal("10.00")));
        assertEquals("Luz",r.getNombre());
        verify(iMotivoCobroRepository).save(any());
        }

    @Test
    void crear_Duplicado() {
        when(iMotivoCobroRepository.existsByNombreIgnoreCase("Luz"))
        .thenReturn(true);
        assertEquals(HttpStatus.CONFLICT,assertThrows(ResponseStatusException.class,()->service.crear(new MotivoCreate("Luz",
        null,BigDecimal.ONE))).getStatusCode());
        }

    @Test
    void actualizar_Exitoso() {
        when(iMotivoCobroRepository.existsByNombreIgnoreCaseAndIdNot("Nueva",1L))
        .thenReturn(false);
        when(iMotivoCobroRepository.findById(1L))
        .thenReturn(Optional.of(motivo));
        assertEquals("Nueva",service.actualizar(1L,new MotivoCreate("Nueva",null,BigDecimal.ONE))
        .getNombre());
        }

    @Test
    void actualizar_NoExiste() {
        when(iMotivoCobroRepository.existsByNombreIgnoreCaseAndIdNot("Nueva",2L))
        .thenReturn(false);
        when(iMotivoCobroRepository.findById(2L))
        .thenReturn(Optional.empty());
        assertThrows(ResponseStatusException.class,()->service.actualizar(2L,new MotivoCreate("Nueva",
        null,BigDecimal.ONE)));
        }

    @Test
    void estado_CambiaEstado() {
        when(iMotivoCobroRepository.findById(1L))
        .thenReturn(Optional.of(motivo));
        service.estado(1L,MotivoCobroEntity.EstadoMotivo.INACTIVO);
        assertEquals(MotivoCobroEntity.EstadoMotivo.INACTIVO,motivo.getEstado());
        }
    }

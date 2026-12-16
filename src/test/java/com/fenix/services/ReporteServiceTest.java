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

class ReporteServiceTest {

    @Mock
    private IPagoRepository iPagoRepository;

    @Mock
    private ICargoRepository iCargoRepository;

    @Mock
    private PagoService servicioPagos;

    @Mock
    private IUsuarioRepository iUsuarioRepository;

    @InjectMocks
    private ReporteService service;

    @Test
    void cajaDiaria_SinPagos() {
        when(iPagoRepository.findAll(any(Specification.class),any(Sort.class)))
        .thenReturn(List.of());
        when(servicioPagos.representar(List.of()))
        .thenReturn(List.of());
        var r=service.cajaDiaria(LocalDate.now());
        assertEquals(0,r.getCantidadPagos());
        assertEquals(BigDecimal.ZERO,r.getTotalRecaudado());
        verify(servicioPagos).representar(List.of());
        }

    @Test
    void deudas_SinPropietarios() {
        when(iUsuarioRepository.findAll(any(Specification.class),any(Pageable.class)))
        .thenReturn(Page.empty());
        assertTrue(service.deudas(null,null,1,20).isEmpty());
        verifyNoInteractions(iCargoRepository);
        }
    }

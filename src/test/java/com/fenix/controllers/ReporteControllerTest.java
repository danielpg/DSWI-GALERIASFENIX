package com.fenix.controllers;

import com.fenix.configuration.GlobalExceptionHandler;
import com.fenix.configuration.RecursoModelAssembler;
import com.fenix.configuration.security.JwtService;
import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import com.fenix.services.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.*;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(controllers = ReporteController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class ReporteControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean IReporteService iReporteService;

    @Test
    void caja_FechaValida() throws Exception {
        when(iReporteService.cajaDiaria(LocalDate.parse("2026-01-05")))
        .thenReturn(new ReporteCajaDTO());
        mvc.perform(get("/api/v1/reportes/caja-diaria").param("fecha","2026-01-05"))
        .andExpect(status().isOk());
        verify(iReporteService).cajaDiaria(LocalDate.parse("2026-01-05"));
    }

    @Test
    void caja_FechaAusente() throws Exception {
        mvc.perform(get("/api/v1/reportes/caja-diaria"))
        .andExpect(status().isBadRequest());
        verifyNoInteractions(iReporteService);
    }

    @Test
    void deudas_RetornaLista() throws Exception {
        when(iReporteService.deudas(null,null,1,20))
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/reportes/deudas-por-propietario"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
        verify(iReporteService).deudas(null,null,1,20);
    }
    }

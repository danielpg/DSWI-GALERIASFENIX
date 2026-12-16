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

@WebMvcTest(controllers = MotivoCobroController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class MotivoCobroControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean RecursoModelAssembler enlaces;
    @MockitoBean IMotivoCobroService iMotivoCobroService;

    @Test
    void listar_RetornaVacio() throws Exception {
        when(iMotivoCobroService.listar(null))
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/motivos-cobro"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
    }

    @Test
    void crear_Correcto() throws Exception {
        when(iMotivoCobroService.crear(any()))
        .thenReturn(new MotivoCobroDTO());
        mvc.perform(post("/api/v1/motivos-cobro").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"Luz\",\"precioSugerido\":10}"))
        .andExpect(status().isCreated());
        verify(iMotivoCobroService).crear(any());
    }

    @Test
    void crear_Invalido() throws Exception {
        mvc.perform(post("/api/v1/motivos-cobro").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"\",\"precioSugerido\":0}"))
        .andExpect(status().isBadRequest());
        verifyNoInteractions(iMotivoCobroService);
    }

    @Test
    void obtener_Existente() throws Exception {
        when(iMotivoCobroService.obtener(1L))
        .thenReturn(new MotivoCobroDTO());
        when(enlaces.respuesta(any(),eq("/api/v1/motivos-cobro/1")))
        .thenReturn(org.springframework.http.ResponseEntity.ok(new MotivoCobroDTO()));
        mvc.perform(get("/api/v1/motivos-cobro/1"))
        .andExpect(status().isOk());
    }

    @Test
    void actualizar_Existente() throws Exception {
        when(iMotivoCobroService.actualizar(eq(1L),any()))
        .thenReturn(new MotivoCobroDTO());
        mvc.perform(put("/api/v1/motivos-cobro/1").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombre\":\"Luz\",\"precioSugerido\":10}"))
        .andExpect(status().isOk());
        verify(iMotivoCobroService).actualizar(eq(1L),any());
    }

    @Test
    void estado_CambiaEstado() throws Exception {
        mvc.perform(patch("/api/v1/motivos-cobro/1/estado").contentType(MediaType.APPLICATION_JSON)
        .content("{\"estado\":\"INACTIVO\"}"))
        .andExpect(status().isOk());
        verify(iMotivoCobroService).estado(1L,MotivoCobroEntity.EstadoMotivo.INACTIVO);
    }
    }

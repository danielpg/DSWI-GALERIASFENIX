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

@WebMvcTest(controllers = PuestoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class PuestoControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean RecursoModelAssembler enlaces;
    @MockitoBean IPuestoService iPuestoService;

    @Test
    void listar_RetornaPagina() throws Exception {
        when(iPuestoService.listar(null,null,null,1,20))
        .thenReturn(new PaginaDTO<>(List.of(),0,1,20));
        mvc.perform(get("/api/v1/puestos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void crear_Valido() throws Exception {
        when(iPuestoService.crear(any()))
        .thenReturn(new PuestoDTO());
        mvc.perform(post("/api/v1/puestos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"codigo\":\"A01\"}"))
        .andExpect(status().isCreated());
        verify(iPuestoService).crear(any());
    }

    @Test
    void crear_Invalido() throws Exception {
        mvc.perform(post("/api/v1/puestos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"codigo\":\"\"}"))
        .andExpect(status().isBadRequest());
        verifyNoInteractions(iPuestoService);
    }

    @Test
    void obtener_Existente() throws Exception {
        when(iPuestoService.obtener(1L))
        .thenReturn(new PuestoDTO());
        when(enlaces.respuesta(any(),eq("/api/v1/puestos/1")))
        .thenReturn(org.springframework.http.ResponseEntity.ok(new PuestoDTO()));
        mvc.perform(get("/api/v1/puestos/1"))
        .andExpect(status().isOk());
    }

    @Test
    void actualizar_Existente() throws Exception {
        when(iPuestoService.actualizar(eq(1L),any()))
        .thenReturn(new PuestoDTO());
        mvc.perform(put("/api/v1/puestos/1").contentType(MediaType.APPLICATION_JSON)
        .content("{\"descripcion\":\"Local\"}"))
        .andExpect(status().isOk());
        verify(iPuestoService).actualizar(eq(1L),any());
    }

    @Test
    void asignar_Existente() throws Exception {
        mvc.perform(post("/api/v1/puestos/1/asignar").contentType(MediaType.APPLICATION_JSON)
        .content("{\"usuarioId\":2}"))
        .andExpect(status().isOk());
        verify(iPuestoService).asignar(1L,2L,null,false);
    }

    @Test
    void cambiarPropietario_Existente() throws Exception {
        mvc.perform(post("/api/v1/puestos/1/cambiar-propietario").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nuevoUsuarioId\":3}"))
        .andExpect(status().isOk());
        verify(iPuestoService).asignar(1L,3L,null,true);
    }

    @Test
    void desocupar_SinCuerpo() throws Exception {
        mvc.perform(post("/api/v1/puestos/1/desocupar"))
        .andExpect(status().isOk());
        verify(iPuestoService).desocupar(1L,null);
    }

    @Test
    void historial_RetornaLista() throws Exception {
        when(iPuestoService.historialPuesto(1L))
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/puestos/1/historial"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
    }
    }

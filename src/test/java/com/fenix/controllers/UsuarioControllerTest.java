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

@WebMvcTest(controllers = UsuarioController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class UsuarioControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean RecursoModelAssembler enlaces;
    @MockitoBean IUsuarioService iUsuarioService;
    @MockitoBean IPuestoService iPuestoService;

    @Test
    void listar_RetornaVacio() throws Exception {
        when(iUsuarioService.listar(null,null,1,20))
        .thenReturn(new PaginaDTO<>(List.of(),0,1,20));
        mvc.perform(get("/api/v1/usuarios"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void crear_Valido() throws Exception {
        when(iUsuarioService.crear(any()))
        .thenReturn(new UsuarioDTO());
        mvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombreUsuario\":\"ana\",\"password\":\"secreto\",\"rolId\":2}"))
        .andExpect(status().isCreated());
        verify(iUsuarioService).crear(any());
    }

    @Test
    void crear_Invalido() throws Exception {
        mvc.perform(post("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombreUsuario\":\"\",\"password\":\"\",\"rolId\":0}"))
        .andExpect(status().isBadRequest());
        verifyNoInteractions(iUsuarioService);
    }

    @Test
    void obtener_Existente() throws Exception {
        when(iUsuarioService.obtener(1L))
        .thenReturn(new UsuarioDTO());
        when(enlaces.respuesta(any(),eq("/api/v1/usuarios/1")))
        .thenReturn(org.springframework.http.ResponseEntity.ok(new UsuarioDTO()));
        mvc.perform(get("/api/v1/usuarios/1"))
        .andExpect(status().isOk());
    }

    @Test
    void actualizar_Existente() throws Exception {
        when(iUsuarioService.actualizar(eq(1L),any()))
        .thenReturn(new UsuarioDTO());
        mvc.perform(put("/api/v1/usuarios/1").contentType(MediaType.APPLICATION_JSON)
        .content("{\"nombres\":\"Ana\"}"))
        .andExpect(status().isOk());
        verify(iUsuarioService).actualizar(eq(1L),any());
    }

    @Test
    void estado_CambiaEstado() throws Exception {
        mvc.perform(patch("/api/v1/usuarios/1/estado").contentType(MediaType.APPLICATION_JSON)
        .content("{\"estado\":\"INACTIVO\"}"))
        .andExpect(status().isOk());
        verify(iUsuarioService).estado(1L,UsuarioEntity.EstadoUsuario.INACTIVO);
    }

    @Test
    void historial_RetornaLista() throws Exception {
        when(iPuestoService.historialUsuario(1L))
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/usuarios/1/historial-puestos"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
        verify(iPuestoService).historialUsuario(1L);
    }
    }

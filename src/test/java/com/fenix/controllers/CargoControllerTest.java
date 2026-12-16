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

@WebMvcTest(controllers = CargoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class CargoControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean RecursoModelAssembler enlaces;
    @MockitoBean ICargoService iCargoService;

    @Test
    void listar_RetornaListaVacia() throws Exception {
        when(iCargoService.listar(null,null,null,null,null,1,20))
        .thenReturn(new PaginaDTO<>(List.of(),0,1,20));
        mvc.perform(get("/api/v1/cargos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items").isEmpty());
        verify(iCargoService).listar(null,null,null,null,null,1,20);
    }

    @Test
    void listar_PasaFiltros() throws Exception {
        when(iCargoService.listar(2L,3L,CargoEntity.EstadoCargo.PENDIENTE,LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-31"),2,10))
        .thenReturn(new PaginaDTO<>(List.of(),0,2,10));
        mvc.perform(get("/api/v1/cargos").param("usuarioId","2").param("puestoId",
        "3").param("estado",
        "PENDIENTE").param("fechaDesde","2026-01-01").param("fechaHasta","2026-01-31").param("page",
        "2").param("pageSize","10"))
        .andExpect(status().isOk());
        verify(iCargoService).listar(2L,3L,CargoEntity.EstadoCargo.PENDIENTE,LocalDate.parse("2026-01-01"),
        LocalDate.parse("2026-01-31"),2,10);
    }

    @Test
    void crear_DatosValidos() throws Exception {
        when(iCargoService.crear(any()))
        .thenReturn(new CargoDTO());
        mvc.perform(post("/api/v1/cargos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"puestoId\":1,\"motivoCobroId\":2,\"monto\":12.5}"))
        .andExpect(status().isCreated());
        verify(iCargoService).crear(any());
    }

    @Test
    void crear_DatosInvalidos() throws Exception {
        mvc.perform(post("/api/v1/cargos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"puestoId\":0}"))
        .andExpect(status().isBadRequest());
        verifyNoInteractions(iCargoService);
    }

    @Test
    void masivo_CreaCargos() throws Exception {
        when(iCargoService.crearMasivo(any()))
        .thenReturn(List.of());
        mvc.perform(post("/api/v1/cargos/generacion-masiva").contentType(MediaType.APPLICATION_JSON)
        .content("{\"puestoIds\":[1,2],\"motivoCobroId\":2,\"monto\":10}"))
        .andExpect(status().isCreated())
        .andExpect(content().json("[]"));
        verify(iCargoService).crearMasivo(any());
    }

    @Test
    void obtener_RespondeConEnlace() throws Exception {
        when(iCargoService.obtener(3L))
        .thenReturn(new CargoDTO());
        when(enlaces.respuesta(any(),eq("/api/v1/cargos/3")))
        .thenReturn(org.springframework.http.ResponseEntity.ok().header("Link","/api/v1/cargos/3")
        .body(new CargoDTO()));
        mvc.perform(get("/api/v1/cargos/3"))
        .andExpect(status().isOk())
        .andExpect(header().exists("Link"));
    }

    @Test
    void estado_Actualiza() throws Exception {
        mvc.perform(patch("/api/v1/cargos/3/estado").contentType(MediaType.APPLICATION_JSON)
        .content("{\"estado\":\"PAGADO\"}"))
        .andExpect(status().isOk());
        verify(iCargoService).estado(3L,CargoEntity.EstadoCargo.PAGADO);
    }
    }

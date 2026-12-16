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

@WebMvcTest(controllers = PagoController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class PagoControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean RecursoModelAssembler enlaces;
    @MockitoBean IPagoService iPagoService;

    @Test
    void listar_RetornaVacio() throws Exception {
        when(iPagoService.listar(null,null,null,1,20))
        .thenReturn(new PaginaDTO<>(List.of(),0,1,20));
        mvc.perform(get("/api/v1/pagos"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.items").isEmpty());
    }

    @Test
    void registrar_PagoValido() throws Exception {
        when(iPagoService.registrar(any()))
        .thenReturn(new PagoDTO());
        mvc.perform(post("/api/v1/pagos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"usuarioId\":2,\"metodoPago\":\"EFECTIVO\",\"cargoIds\":[1]}"))
        .andExpect(status().isCreated());
        verify(iPagoService).registrar(any());
    }

    @Test
    void registrar_EntradaInvalida() throws Exception {
        mvc.perform(post("/api/v1/pagos").contentType(MediaType.APPLICATION_JSON)
        .content("{\"usuarioId\":0}"))
        .andExpect(status().isBadRequest());
        verifyNoInteractions(iPagoService);
    }

    @Test
    void obtener_Existente() throws Exception {
        when(iPagoService.obtener(1L))
        .thenReturn(new PagoDTO());
        when(enlaces.respuesta(any(),eq("/api/v1/pagos/1")))
        .thenReturn(org.springframework.http.ResponseEntity.ok(new PagoDTO()));
        mvc.perform(get("/api/v1/pagos/1"))
        .andExpect(status().isOk());
    }

    @Test
    void comprobante_RetornaHtml() throws Exception {
        when(iPagoService.comprobante(1L))
        .thenReturn("<article>comprobante</article>");
        mvc.perform(get("/api/v1/pagos/1/comprobante"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith("text/html"))
        .andExpect(content().string(org.hamcrest.Matchers.containsString("comprobante")));
    }
    }

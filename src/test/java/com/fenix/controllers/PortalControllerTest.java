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

@WebMvcTest(controllers = PortalController.class)
@AutoConfigureMockMvc(addFilters = false)
@Import(GlobalExceptionHandler.class)
class PortalControllerTest {
    @MockitoBean JwtService jwtFilter;
    @MockitoBean UserDetailsService userDetailsService;
    @Autowired MockMvc mvc;
    @MockitoBean IPuestoService iPuestoService;
    @MockitoBean ICargoService iCargoService;
    @MockitoBean IPagoService iPagoService;

    @Test
    void puestos_RetornaLista() throws Exception {
        when(iPuestoService.misPuestos())
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/portal/mis-puestos"))
        .andExpect(status().isOk())
        .andExpect(content().json("[]"));
        verify(iPuestoService).misPuestos();
    }

    @Test
    void cargos_PasaEstado() throws Exception {
        when(iCargoService.misCargos(CargoEntity.EstadoCargo.PAGADO))
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/portal/mis-cargos").param("estado","PAGADO"))
        .andExpect(status().isOk());
        verify(iCargoService).misCargos(CargoEntity.EstadoCargo.PAGADO);
    }

    @Test
    void pagos_UsaPaginacionDefault() throws Exception {
        when(iPagoService.misPagos(1,20))
        .thenReturn(List.of());
        mvc.perform(get("/api/v1/portal/mis-pagos"))
        .andExpect(status().isOk());
        verify(iPagoService).misPagos(1,20);
    }

    @Test
    void resumen_RetornaResumen() throws Exception {
        when(iCargoService.resumen())
        .thenReturn(new ResumenDeudasDTO());
        mvc.perform(get("/api/v1/portal/mis-deudas/resumen"))
        .andExpect(status().isOk());
        verify(iCargoService).resumen();
    }
    }

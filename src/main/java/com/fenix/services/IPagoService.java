package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.PagoCreate;
import java.time.LocalDate;
import java.util.List;

public interface IPagoService {
    PaginaDTO<PagoDTO> listar(Long propietario,LocalDate desde,LocalDate hasta,int page,int size);
    PagoDTO obtener(Long id);
    PagoDTO registrar(PagoCreate req);
    String comprobante(Long id);
    List<PagoDTO> misPagos(int page,int size);
}

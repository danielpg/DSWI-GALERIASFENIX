package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import java.util.List;

public interface IPuestoService {
    PaginaDTO<PuestoDTO> listar(PuestoEntity.EstadoPuesto estado,Long usuarioId,String codigo,int page,int size);
    PuestoDTO obtener(Long id);
    PuestoDTO crear(PuestoCreate req);
    PuestoDTO actualizar(Long id,PuestoUpdate req);
    void asignar(Long id,Long usuarioId,String observacion,boolean cambio);
    void desocupar(Long id,String observacion);
    List<HistorialPropietarioPuestoDTO> historialPuesto(Long id);
    List<HistorialPropietarioPuestoDTO> historialUsuario(Long id);
    List<PuestoDTO> misPuestos();
}

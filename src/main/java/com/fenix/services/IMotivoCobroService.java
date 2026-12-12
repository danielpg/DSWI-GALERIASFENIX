package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.MotivoCreate;
import java.util.List;

public interface IMotivoCobroService {
    List<MotivoCobroDTO> listar(MotivoCobroEntity.EstadoMotivo estado);
    MotivoCobroDTO obtener(Long id);
    MotivoCobroDTO crear(MotivoCreate req);
    MotivoCobroDTO actualizar(Long id,MotivoCreate req);
    void estado(Long id,MotivoCobroEntity.EstadoMotivo estado);
}

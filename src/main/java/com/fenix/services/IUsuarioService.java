package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.UsuarioCreate;
import com.fenix.models.SolicitudesDTO.UsuarioUpdate;

public interface IUsuarioService {
    PaginaDTO<UsuarioDTO> listar(UsuarioEntity.EstadoUsuario estado,Long rolId,int page,int size);
    UsuarioDTO obtener(Long id);
    UsuarioDTO crear(UsuarioCreate dto);
    UsuarioDTO actualizar(Long id,UsuarioUpdate dto);
    void estado(Long id,UsuarioEntity.EstadoUsuario estado);
    UsuarioDTO perfil(String nombre);
    UsuarioDTO registrarAcceso(String nombre);
}

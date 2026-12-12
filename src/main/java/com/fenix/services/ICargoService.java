package com.fenix.services;

import com.fenix.models.*;
import com.fenix.models.SolicitudesDTO.*;
import java.time.LocalDate;
import java.util.List;

public interface ICargoService {
    PaginaDTO<CargoDTO> listar(Long usuarioId,Long puestoId,CargoEntity.EstadoCargo estado,LocalDate desde,LocalDate hasta,int page,int size);
    CargoDTO obtener(Long id);
    CargoDTO crear(CargoCreate req);
    List<CargoDTO> crearMasivo(CargoMasivoCreate req);
    void estado(Long id,CargoEntity.EstadoCargo estado);
    List<CargoDTO> misCargos(CargoEntity.EstadoCargo estado);
    ResumenDeudasDTO resumen();
}

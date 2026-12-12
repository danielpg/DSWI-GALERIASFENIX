package com.fenix.services;

import com.fenix.models.*;
import java.time.LocalDate;
import java.util.List;

public interface IReporteService {
    ReporteCajaDTO cajaDiaria(LocalDate fecha);
    List<ReporteDeudaDTO> deudas(Long usuario,CargoEntity.EstadoCargo estado,int page,int size);
}

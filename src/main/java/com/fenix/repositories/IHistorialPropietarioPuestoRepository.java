package com.fenix.repositories;

import com.fenix.models.HistorialPropietarioPuestoEntity;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IHistorialPropietarioPuestoRepository extends JpaRepository<HistorialPropietarioPuestoEntity,Long> {
    Optional<HistorialPropietarioPuestoEntity> findFirstByPuestoIdAndFechaFinIsNullOrderByIdDesc(Long id);
    List<HistorialPropietarioPuestoEntity> findByPuestoIdOrderByIdDesc(Long id);
    List<HistorialPropietarioPuestoEntity> findByUsuarioIdOrderByIdDesc(Long id);
}

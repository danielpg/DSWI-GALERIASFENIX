package com.fenix.repositories;

import com.fenix.models.MotivoCobroEntity;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IMotivoCobroRepository extends JpaRepository<MotivoCobroEntity,Long> {
    List<MotivoCobroEntity> findByEstadoOrderByNombre(MotivoCobroEntity.EstadoMotivo estado);
    List<MotivoCobroEntity> findAllByOrderByNombre();
    boolean existsByNombreIgnoreCase(String nombre);
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre,Long id);
}

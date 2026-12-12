package com.fenix.repositories;

import com.fenix.models.PuestoEntity;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IPuestoRepository extends JpaRepository<PuestoEntity,Long>, JpaSpecificationExecutor<PuestoEntity> {
    List<PuestoEntity> findByUsuarioIdOrderByCodigo(Long usuarioId);
    boolean existsByCodigoIgnoreCase(String codigo);
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select p from PuestoEntity p where p.id = :id")
    Optional<PuestoEntity> bloquear(@Param("id") Long id);
}

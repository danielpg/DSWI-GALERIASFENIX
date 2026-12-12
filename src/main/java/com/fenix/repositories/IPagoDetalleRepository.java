package com.fenix.repositories;

import com.fenix.models.PagoDetalleEntity;
import java.util.List;
import org.springframework.data.jpa.repository.*;
import org.springframework.stereotype.Repository;

@Repository
public interface IPagoDetalleRepository extends JpaRepository<PagoDetalleEntity,Long> {
    @EntityGraph(attributePaths={"cargo","cargo.puesto"})
    List<PagoDetalleEntity> findByPagoIdOrderById(Long id);
    @EntityGraph(attributePaths={"cargo","cargo.puesto"})
    List<PagoDetalleEntity> findByPagoIdInOrderById(List<Long> ids);
    boolean existsByCargoId(Long id);
}

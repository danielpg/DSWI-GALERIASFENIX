package com.fenix.repositories;

import com.fenix.models.CargoEntity;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ICargoRepository extends JpaRepository<CargoEntity,Long>, JpaSpecificationExecutor<CargoEntity> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from CargoEntity c where c.id = :id")
    Optional<CargoEntity> bloquear(@Param("id") Long id);
}

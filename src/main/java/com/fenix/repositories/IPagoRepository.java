package com.fenix.repositories;

import com.fenix.models.PagoEntity;
import java.util.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface IPagoRepository extends JpaRepository<PagoEntity,Long>, JpaSpecificationExecutor<PagoEntity> {}

package com.fenix.repositories;

import com.fenix.models.LibroEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ILibroRepository extends JpaRepository<LibroEntity, Long> {
}

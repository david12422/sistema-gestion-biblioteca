package com.sena.biblioteca.repository;

import com.sena.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    boolean existsByLibroIdAndDevueltoFalse(Long libroId);
    boolean existsByLibroId(Long libroId);
    boolean existsByLectorId(Long lectorId);
}

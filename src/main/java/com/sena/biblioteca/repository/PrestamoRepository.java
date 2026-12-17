package com.sena.biblioteca.repository;

import com.sena.biblioteca.model.Prestamo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

/** Acceso a datos de préstamos. */
public interface PrestamoRepository extends JpaRepository<Prestamo, Long> {
    boolean existsByLibroIdAndDevueltoFalse(Long libroId);
    boolean existsByLibroId(Long libroId);
    boolean existsByLectorId(Long lectorId);
    List<Prestamo> findByDevueltoFalse();
    List<Prestamo> findByLectorId(Long lectorId);
}

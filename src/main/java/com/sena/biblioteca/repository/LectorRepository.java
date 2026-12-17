package com.sena.biblioteca.repository;

import com.sena.biblioteca.model.Lector;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de lectores. */
public interface LectorRepository extends JpaRepository<Lector, Long> {
    boolean existsByCorreo(String correo);
    boolean existsByDocumento(String documento);
    boolean existsByCorreoAndIdNot(String correo, Long id);
    boolean existsByDocumentoAndIdNot(String documento, Long id);
}

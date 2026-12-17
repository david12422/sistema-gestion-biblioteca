package com.sena.biblioteca.repository;

import com.sena.biblioteca.model.Administrador;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a datos de administradores. */
public interface AdministradorRepository extends JpaRepository<Administrador, Long> {
    boolean existsByCorreo(String correo);

    boolean existsByCorreoAndIdNot(String correo, Long id);
}

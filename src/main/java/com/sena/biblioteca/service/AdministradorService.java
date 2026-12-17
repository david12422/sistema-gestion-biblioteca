package com.sena.biblioteca.service;

import com.sena.biblioteca.dto.AdministradorRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Administrador;
import com.sena.biblioteca.repository.AdministradorRepository;
import java.util.List;
import org.springframework.stereotype.Service;

/** Reglas de negocio para la gestión de administradores. */
@Service
public class AdministradorService {
    private final AdministradorRepository repository;

    public AdministradorService(AdministradorRepository repository) {
        this.repository = repository;
    }

    public List<Administrador> listar() {
        return repository.findAll();
    }

    public Administrador obtener(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Administrador no encontrado: " + id));
    }

    public Administrador crear(AdministradorRequest r) {
        if (repository.existsByCorreo(r.correo())) {
            throw new ConflictoException("Ya existe un administrador con el correo " + r.correo() + ".");
        }
        return repository.save(new Administrador(r.nombre(), r.correo(), r.cargo()));
    }

    public Administrador actualizar(Long id, AdministradorRequest r) {
        Administrador administrador = obtener(id);
        if (repository.existsByCorreoAndIdNot(r.correo(), id)) {
            throw new ConflictoException("Ya existe otro administrador con el correo " + r.correo() + ".");
        }
        administrador.setNombre(r.nombre());
        administrador.setCorreo(r.correo());
        administrador.setCargo(r.cargo());
        return repository.save(administrador);
    }

    public void eliminar(Long id) {
        repository.delete(obtener(id));
    }
}

package com.sena.biblioteca.service;

import com.sena.biblioteca.dto.LectorRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.repository.LectorRepository;
import com.sena.biblioteca.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Reglas de negocio para la gestión de lectores. */
@Service
public class LectorService {
    private final LectorRepository repository;
    private final PrestamoRepository prestamoRepository;

    public LectorService(LectorRepository repository, PrestamoRepository prestamoRepository) {
        this.repository = repository;
        this.prestamoRepository = prestamoRepository;
    }

    public List<Lector> listar() {
        return repository.findAll();
    }

    public Lector obtener(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Lector no encontrado: " + id));
    }

    public Lector crear(LectorRequest r) {
        if (repository.existsByCorreo(r.correo())) {
            throw new ConflictoException("Ya existe un lector con el correo " + r.correo() + ".");
        }
        if (repository.existsByDocumento(r.documento())) {
            throw new ConflictoException("Ya existe un lector con el documento " + r.documento() + ".");
        }
        return repository.save(new Lector(r.nombre(), r.correo(), r.documento()));
    }

    public Lector actualizar(Long id, LectorRequest r) {
        Lector lector = obtener(id);
        if (repository.existsByCorreoAndIdNot(r.correo(), id)) {
            throw new ConflictoException("Ya existe otro lector con el correo " + r.correo() + ".");
        }
        if (repository.existsByDocumentoAndIdNot(r.documento(), id)) {
            throw new ConflictoException("Ya existe otro lector con el documento " + r.documento() + ".");
        }
        lector.setNombre(r.nombre());
        lector.setCorreo(r.correo());
        lector.setDocumento(r.documento());
        return repository.save(lector);
    }

    @Transactional
    public void eliminar(Long id) {
        Lector lector = obtener(id);
        if (prestamoRepository.existsByLectorId(id)) {
            throw new ConflictoException("No se puede eliminar un lector con préstamos registrados.");
        }
        repository.delete(lector);
    }
}

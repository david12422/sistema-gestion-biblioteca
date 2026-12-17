package com.sena.biblioteca.service;

import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.*;
import com.sena.biblioteca.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class PrestamoService {
    private final PrestamoRepository prestamoRepository;
    private final LibroRepository libroRepository;
    private final LectorRepository lectorRepository;

    public PrestamoService(PrestamoRepository p, LibroRepository l, LectorRepository r) {
        this.prestamoRepository = p;
        this.libroRepository = l;
        this.lectorRepository = r;
    }

    public List<Prestamo> listar() { return prestamoRepository.findAll(); }

    public List<Prestamo> listarActivos() { return prestamoRepository.findByDevueltoFalse(); }

    public List<Prestamo> listarPorLector(Long lectorId) {
        if (!lectorRepository.existsById(lectorId)) {
            throw new RecursoNoEncontradoException("Lector no encontrado: " + lectorId);
        }
        return prestamoRepository.findByLectorId(lectorId);
    }

    public Prestamo obtener(Long id) {
        return prestamoRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Préstamo no encontrado: " + id));
    }

    @Transactional
    public Prestamo crear(Long libroId, Long lectorId) {
        Libro libro = libroRepository.findById(libroId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Libro no encontrado: " + libroId));
        Lector lector = lectorRepository.findById(lectorId)
            .orElseThrow(() -> new RecursoNoEncontradoException("Lector no encontrado: " + lectorId));
        if (!libro.isDisponible() || prestamoRepository.existsByLibroIdAndDevueltoFalse(libroId)) {
            throw new ConflictoException("El libro no está disponible para préstamo.");
        }
        libro.setDisponible(false);
        libroRepository.save(libro);
        return prestamoRepository.save(new Prestamo(libro, lector));
    }

    @Transactional
    public Prestamo devolver(Long id) {
        Prestamo prestamo = obtener(id);
        if (prestamo.isDevuelto()) {
            throw new ConflictoException("Este préstamo ya fue devuelto.");
        }
        prestamo.registrarDevolucion();
        prestamo.getLibro().setDisponible(true);
        libroRepository.save(prestamo.getLibro());
        return prestamoRepository.save(prestamo);
    }
}

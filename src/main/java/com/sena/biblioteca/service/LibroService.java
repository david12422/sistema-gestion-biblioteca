package com.sena.biblioteca.service;

import com.sena.biblioteca.dto.LibroRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.repository.LibroRepository;
import com.sena.biblioteca.repository.PrestamoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

/** Reglas de negocio para la gestión de libros. */
@Service
public class LibroService {
    private final LibroRepository libroRepository;
    private final PrestamoRepository prestamoRepository;

    public LibroService(LibroRepository libroRepository, PrestamoRepository prestamoRepository) {
        this.libroRepository = libroRepository;
        this.prestamoRepository = prestamoRepository;
    }

    public List<Libro> listar() {
        return libroRepository.findAll();
    }

    public List<Libro> listarDisponibles() {
        return libroRepository.findByDisponibleTrue();
    }

    public Libro obtener(Long id) {
        return libroRepository.findById(id)
            .orElseThrow(() -> new RecursoNoEncontradoException("Libro no encontrado: " + id));
    }

    public Libro crear(LibroRequest request) {
        String isbn = normalizarIsbn(request.isbn());
        if (isbn != null && libroRepository.existsByIsbn(isbn)) {
            throw new ConflictoException("Ya existe un libro con el ISBN " + isbn + ".");
        }
        Libro libro = new Libro();
        copiar(request, libro, isbn);
        return libroRepository.save(libro);
    }

    public Libro actualizar(Long id, LibroRequest request) {
        Libro libro = obtener(id);
        String isbn = normalizarIsbn(request.isbn());
        if (isbn != null && libroRepository.existsByIsbnAndIdNot(isbn, id)) {
            throw new ConflictoException("Ya existe otro libro con el ISBN " + isbn + ".");
        }
        copiar(request, libro, isbn);
        return libroRepository.save(libro);
    }

    @Transactional
    public void eliminar(Long id) {
        Libro libro = obtener(id);
        if (prestamoRepository.existsByLibroIdAndDevueltoFalse(id)) {
            throw new ConflictoException("No se puede eliminar un libro con un préstamo activo.");
        }
        if (prestamoRepository.existsByLibroId(id)) {
            throw new ConflictoException("No se puede eliminar un libro con historial de préstamos.");
        }
        libroRepository.delete(libro);
    }

    /** Un ISBN vacío se guarda como null para no chocar con la restricción única. */
    private String normalizarIsbn(String isbn) {
        return (isbn == null || isbn.isBlank()) ? null : isbn.trim();
    }

    private void copiar(LibroRequest r, Libro l, String isbn) {
        l.setTitulo(r.titulo());
        l.setAutor(r.autor());
        l.setCategoria(r.categoria());
        l.setIsbn(isbn);
    }
}

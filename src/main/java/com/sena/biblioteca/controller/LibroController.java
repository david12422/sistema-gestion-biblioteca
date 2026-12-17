package com.sena.biblioteca.controller;

import com.sena.biblioteca.dto.LibroRequest;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.service.LibroService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
public class LibroController {
    private final LibroService service;
    public LibroController(LibroService service) { this.service = service; }

    @GetMapping public List<Libro> listar() { return service.listar(); }
    @GetMapping("/disponibles") public List<Libro> listarDisponibles() { return service.listarDisponibles(); }
    @GetMapping("/{id}") public Libro obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Libro crear(@Valid @RequestBody LibroRequest request) { return service.crear(request); }
    @PutMapping("/{id}") public Libro actualizar(@PathVariable Long id, @Valid @RequestBody LibroRequest request) {
        return service.actualizar(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}

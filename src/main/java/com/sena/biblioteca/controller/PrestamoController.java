package com.sena.biblioteca.controller;

import com.sena.biblioteca.model.Prestamo;
import com.sena.biblioteca.service.PrestamoService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST para préstamos, devoluciones y consultas de préstamos. */
@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
    private final PrestamoService service;

    public PrestamoController(PrestamoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Prestamo> listar() {
        return service.listar();
    }

    @GetMapping("/activos")
    public List<Prestamo> listarActivos() {
        return service.listarActivos();
    }

    @GetMapping("/lector/{lectorId}")
    public List<Prestamo> listarPorLector(@PathVariable Long lectorId) {
        return service.listarPorLector(lectorId);
    }

    @GetMapping("/{id}")
    public Prestamo obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Prestamo crear(@RequestParam Long libroId, @RequestParam Long lectorId) {
        return service.crear(libroId, lectorId);
    }

    @PutMapping("/{id}/devolver")
    public Prestamo devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}

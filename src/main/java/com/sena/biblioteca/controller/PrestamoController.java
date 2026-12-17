package com.sena.biblioteca.controller;

import com.sena.biblioteca.model.Prestamo;
import com.sena.biblioteca.service.PrestamoService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/prestamos")
public class PrestamoController {
    private final PrestamoService service;
    public PrestamoController(PrestamoService service) { this.service = service; }

    @GetMapping public List<Prestamo> listar() { return service.listar(); }
    @GetMapping("/activos") public List<Prestamo> listarActivos() { return service.listarActivos(); }
    @GetMapping("/lector/{lectorId}") public List<Prestamo> listarPorLector(@PathVariable Long lectorId) {
        return service.listarPorLector(lectorId);
    }
    @GetMapping("/{id}") public Prestamo obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Prestamo crear(@RequestParam Long libroId, @RequestParam Long lectorId) {
        return service.crear(libroId, lectorId);
    }
    @PutMapping("/{id}/devolver") public Prestamo devolver(@PathVariable Long id) {
        return service.devolver(id);
    }
}

package com.sena.biblioteca.controller;

import com.sena.biblioteca.dto.LectorRequest;
import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.service.LectorService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/lectores")
public class LectorController {
    private final LectorService service;
    public LectorController(LectorService service) { this.service = service; }

    @GetMapping public List<Lector> listar() { return service.listar(); }
    @GetMapping("/{id}") public Lector obtener(@PathVariable Long id) { return service.obtener(id); }
    @PostMapping @ResponseStatus(HttpStatus.CREATED)
    public Lector crear(@Valid @RequestBody LectorRequest request) { return service.crear(request); }
    @PutMapping("/{id}") public Lector actualizar(@PathVariable Long id, @Valid @RequestBody LectorRequest request) {
        return service.actualizar(id, request);
    }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) { service.eliminar(id); }
}

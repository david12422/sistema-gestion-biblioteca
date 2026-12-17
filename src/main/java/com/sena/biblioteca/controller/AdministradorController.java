package com.sena.biblioteca.controller;

import com.sena.biblioteca.dto.AdministradorRequest;
import com.sena.biblioteca.model.Administrador;
import com.sena.biblioteca.service.AdministradorService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Endpoints REST para el CRUD de administradores. */
@RestController
@RequestMapping("/api/administradores")
public class AdministradorController {
    private final AdministradorService service;

    public AdministradorController(AdministradorService service) {
        this.service = service;
    }

    @GetMapping
    public List<Administrador> listar() {
        return service.listar();
    }

    @GetMapping("/{id}")
    public Administrador obtener(@PathVariable Long id) {
        return service.obtener(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Administrador crear(@Valid @RequestBody AdministradorRequest request) {
        return service.crear(request);
    }

    @PutMapping("/{id}")
    public Administrador actualizar(@PathVariable Long id, @Valid @RequestBody AdministradorRequest request) {
        return service.actualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        service.eliminar(id);
    }
}

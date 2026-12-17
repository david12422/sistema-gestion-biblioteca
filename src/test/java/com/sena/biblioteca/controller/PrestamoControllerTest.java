package com.sena.biblioteca.controller;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.model.Prestamo;
import com.sena.biblioteca.service.PrestamoService;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de la capa web de préstamos: códigos HTTP, parámetros y consultas. */
@WebMvcTest(PrestamoController.class)
class PrestamoControllerTest {
    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private PrestamoService service;

    private Prestamo prestamo;

    @BeforeEach
    void preparar() {
        Libro libro = new Libro();
        libro.setTitulo("Rayuela");
        libro.setDisponible(false);
        prestamo = new Prestamo(libro, new Lector("Laura", "laura@example.com", "1020"));
    }

    @Test
    void listarResponde200() throws Exception {
        when(service.listar()).thenReturn(List.of(prestamo));
        mvc.perform(get("/api/prestamos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].libro.titulo").value("Rayuela"));
    }

    @Test
    void listarActivosResponde200() throws Exception {
        when(service.listarActivos()).thenReturn(List.of(prestamo));
        mvc.perform(get("/api/prestamos/activos"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].devuelto").value(false));
    }

    @Test
    void listarPorLectorResponde200() throws Exception {
        when(service.listarPorLector(1L)).thenReturn(List.of(prestamo));
        mvc.perform(get("/api/prestamos/lector/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].lector.nombre").value("Laura"));
    }

    @Test
    void listarPorLectorInexistenteResponde404() throws Exception {
        when(service.listarPorLector(9L)).thenThrow(new RecursoNoEncontradoException("Lector no encontrado: 9"));
        mvc.perform(get("/api/prestamos/lector/9")).andExpect(status().isNotFound());
    }

    @Test
    void obtenerResponde200() throws Exception {
        when(service.obtener(1L)).thenReturn(prestamo);
        mvc.perform(get("/api/prestamos/1")).andExpect(status().isOk());
    }

    @Test
    void crearResponde201() throws Exception {
        when(service.crear(1L, 1L)).thenReturn(prestamo);
        mvc.perform(post("/api/prestamos").param("libroId", "1").param("lectorId", "1"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.libro.disponible").value(false));
    }

    @Test
    void crearConLibroNoDisponibleResponde409() throws Exception {
        when(service.crear(1L, 1L)).thenThrow(new ConflictoException("El libro no está disponible para préstamo."));
        mvc.perform(post("/api/prestamos").param("libroId", "1").param("lectorId", "1"))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensaje").value("El libro no está disponible para préstamo."));
    }

    @Test
    void crearSinParametrosResponde400() throws Exception {
        mvc.perform(post("/api/prestamos"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("libroId")));
        verifyNoInteractions(service);
    }

    @Test
    void crearConParametroNoNumericoResponde400() throws Exception {
        mvc.perform(post("/api/prestamos").param("libroId", "uno").param("lectorId", "1"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void devolverResponde200() throws Exception {
        prestamo.registrarDevolucion();
        when(service.devolver(1L)).thenReturn(prestamo);
        mvc.perform(put("/api/prestamos/1/devolver"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.devuelto").value(true));
    }

    @Test
    void devolverDosVecesResponde409() throws Exception {
        when(service.devolver(1L)).thenThrow(new ConflictoException("Este préstamo ya fue devuelto."));
        mvc.perform(put("/api/prestamos/1/devolver")).andExpect(status().isConflict());
    }

    @Test
    void rutaInexistenteResponde404() throws Exception {
        mvc.perform(get("/api/prestamos/1/no-existe")).andExpect(status().isNotFound());
    }
}

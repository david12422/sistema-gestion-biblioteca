package com.sena.biblioteca.controller;

import com.sena.biblioteca.dto.LibroRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.service.LibroService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Pruebas de la capa web: códigos HTTP y validaciones. */
@WebMvcTest(LibroController.class)
class LibroControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean LibroService service;

    private Libro libro() {
        Libro l = new Libro();
        l.setTitulo("Rayuela");
        l.setAutor("Cortázar");
        l.setCategoria("Novela");
        return l;
    }

    @Test
    void listarResponde200() throws Exception {
        when(service.listar()).thenReturn(List.of(libro()));
        mvc.perform(get("/api/libros"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].titulo").value("Rayuela"));
    }

    @Test
    void listarDisponiblesResponde200() throws Exception {
        when(service.listarDisponibles()).thenReturn(List.of(libro()));
        mvc.perform(get("/api/libros/disponibles"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].disponible").value(true));
    }

    @Test
    void obtenerResponde200() throws Exception {
        when(service.obtener(1L)).thenReturn(libro());
        mvc.perform(get("/api/libros/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.autor").value("Cortázar"));
    }

    @Test
    void actualizarResponde200() throws Exception {
        when(service.actualizar(org.mockito.ArgumentMatchers.eq(1L), any(LibroRequest.class))).thenReturn(libro());
        mvc.perform(put("/api/libros/1").contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"Rayuela\",\"autor\":\"Cortázar\",\"categoria\":\"Novela\"}"))
            .andExpect(status().isOk());
    }

    @Test
    void crearValidoResponde201() throws Exception {
        when(service.crear(any(LibroRequest.class))).thenReturn(libro());
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"Rayuela\",\"autor\":\"Cortázar\",\"categoria\":\"Novela\"}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.disponible").value(true));
    }

    @Test
    void crearConCamposVaciosResponde400() throws Exception {
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"\",\"autor\":\"\",\"categoria\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("titulo")));
        verifyNoInteractions(service);
    }

    @Test
    void tituloDeMasDe150CaracteresResponde400() throws Exception {
        String largo = "a".repeat(151);
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON)
                .content("{\"titulo\":\"" + largo + "\",\"autor\":\"A\",\"categoria\":\"C\"}"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void jsonMalformadoResponde400() throws Exception {
        mvc.perform(post("/api/libros").contentType(MediaType.APPLICATION_JSON).content("{titulo"))
            .andExpect(status().isBadRequest());
    }

    @Test
    void idNoNumericoResponde400() throws Exception {
        mvc.perform(get("/api/libros/abc")).andExpect(status().isBadRequest());
    }

    @Test
    void libroInexistenteResponde404() throws Exception {
        when(service.obtener(99L)).thenThrow(new RecursoNoEncontradoException("Libro no encontrado: 99"));
        mvc.perform(get("/api/libros/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensaje").value("Libro no encontrado: 99"));
    }

    @Test
    void eliminarConPrestamoActivoResponde409() throws Exception {
        doThrow(new ConflictoException("préstamo activo")).when(service).eliminar(1L);
        mvc.perform(delete("/api/libros/1")).andExpect(status().isConflict());
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/libros/1")).andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }
}

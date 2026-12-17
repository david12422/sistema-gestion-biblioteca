package com.sena.biblioteca.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sena.biblioteca.dto.LectorRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.service.LectorService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de la capa web de lectores: códigos HTTP y validaciones. */
@WebMvcTest(LectorController.class)
class LectorControllerTest {
    private static final String JSON_VALIDO =
        "{\"nombre\":\"Laura Gómez\",\"correo\":\"laura@example.com\",\"documento\":\"1020\"}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private LectorService service;

    private final Lector lector = new Lector("Laura Gómez", "laura@example.com", "1020");

    @Test
    void listarResponde200() throws Exception {
        when(service.listar()).thenReturn(List.of(lector));
        mvc.perform(get("/api/lectores"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].correo").value("laura@example.com"));
    }

    @Test
    void obtenerResponde200() throws Exception {
        when(service.obtener(1L)).thenReturn(lector);
        mvc.perform(get("/api/lectores/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.documento").value("1020"));
    }

    @Test
    void obtenerInexistenteResponde404() throws Exception {
        when(service.obtener(9L)).thenThrow(new RecursoNoEncontradoException("Lector no encontrado: 9"));
        mvc.perform(get("/api/lectores/9"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.mensaje").value("Lector no encontrado: 9"));
    }

    @Test
    void crearValidoResponde201() throws Exception {
        when(service.crear(any(LectorRequest.class))).thenReturn(lector);
        mvc.perform(post("/api/lectores").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("Laura Gómez"));
    }

    @Test
    void crearConCorreoInvalidoResponde400() throws Exception {
        mvc.perform(post("/api/lectores").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Laura\",\"correo\":\"correo-malo\",\"documento\":\"1020\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("correo")));
        verifyNoInteractions(service);
    }

    @Test
    void crearDuplicadoResponde409() throws Exception {
        when(service.crear(any(LectorRequest.class))).thenThrow(new ConflictoException("documento duplicado"));
        mvc.perform(post("/api/lectores").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isConflict());
    }

    @Test
    void restriccionDeBaseDeDatosResponde409() throws Exception {
        when(service.crear(any(LectorRequest.class))).thenThrow(new DataIntegrityViolationException("unique"));
        mvc.perform(post("/api/lectores").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.mensaje").value("El registro entra en conflicto con datos existentes."));
    }

    @Test
    void errorInesperadoResponde500SinDetallesInternos() throws Exception {
        when(service.listar()).thenThrow(new IllegalStateException("detalle interno"));
        mvc.perform(get("/api/lectores"))
            .andExpect(status().isInternalServerError())
            .andExpect(jsonPath("$.mensaje").value("Ocurrió un error interno."));
    }

    @Test
    void actualizarResponde200() throws Exception {
        when(service.actualizar(eq(1L), any(LectorRequest.class))).thenReturn(lector);
        mvc.perform(put("/api/lectores/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isOk());
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/lectores/1")).andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }

    @Test
    void eliminarConPrestamosResponde409() throws Exception {
        doThrow(new ConflictoException("tiene préstamos")).when(service).eliminar(1L);
        mvc.perform(delete("/api/lectores/1")).andExpect(status().isConflict());
    }

    @Test
    void metodoNoPermitidoResponde405() throws Exception {
        mvc.perform(delete("/api/lectores")).andExpect(status().isMethodNotAllowed());
    }
}

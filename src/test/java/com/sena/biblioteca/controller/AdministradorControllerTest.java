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

import com.sena.biblioteca.dto.AdministradorRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Administrador;
import com.sena.biblioteca.service.AdministradorService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/** Pruebas de la capa web de administradores: códigos HTTP y validaciones. */
@WebMvcTest(AdministradorController.class)
class AdministradorControllerTest {
    private static final String JSON_VALIDO =
        "{\"nombre\":\"Ana Gómez\",\"correo\":\"ana@example.com\",\"cargo\":\"Coordinadora\"}";

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AdministradorService service;

    private final Administrador administrador = new Administrador("Ana Gómez", "ana@example.com", "Coordinadora");

    @Test
    void listarResponde200() throws Exception {
        when(service.listar()).thenReturn(List.of(administrador));
        mvc.perform(get("/api/administradores"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].cargo").value("Coordinadora"));
    }

    @Test
    void obtenerResponde200() throws Exception {
        when(service.obtener(1L)).thenReturn(administrador);
        mvc.perform(get("/api/administradores/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.correo").value("ana@example.com"));
    }

    @Test
    void obtenerInexistenteResponde404() throws Exception {
        when(service.obtener(9L)).thenThrow(new RecursoNoEncontradoException("Administrador no encontrado: 9"));
        mvc.perform(get("/api/administradores/9")).andExpect(status().isNotFound());
    }

    @Test
    void crearValidoResponde201() throws Exception {
        when(service.crear(any(AdministradorRequest.class))).thenReturn(administrador);
        mvc.perform(post("/api/administradores").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nombre").value("Ana Gómez"));
    }

    @Test
    void crearConCargoVacioResponde400() throws Exception {
        mvc.perform(post("/api/administradores").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"ana@example.com\",\"cargo\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.mensaje").value(org.hamcrest.Matchers.containsString("cargo")));
        verifyNoInteractions(service);
    }

    @Test
    void crearConCorreoInvalidoResponde400() throws Exception {
        mvc.perform(post("/api/administradores").contentType(MediaType.APPLICATION_JSON)
                .content("{\"nombre\":\"Ana\",\"correo\":\"correo-malo\",\"cargo\":\"Jefe\"}"))
            .andExpect(status().isBadRequest());
        verifyNoInteractions(service);
    }

    @Test
    void crearDuplicadoResponde409() throws Exception {
        when(service.crear(any(AdministradorRequest.class))).thenThrow(new ConflictoException("correo duplicado"));
        mvc.perform(post("/api/administradores").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isConflict());
    }

    @Test
    void actualizarResponde200() throws Exception {
        when(service.actualizar(eq(1L), any(AdministradorRequest.class))).thenReturn(administrador);
        mvc.perform(put("/api/administradores/1").contentType(MediaType.APPLICATION_JSON).content(JSON_VALIDO))
            .andExpect(status().isOk());
    }

    @Test
    void eliminarResponde204() throws Exception {
        mvc.perform(delete("/api/administradores/1")).andExpect(status().isNoContent());
        verify(service).eliminar(1L);
    }

    @Test
    void eliminarInexistenteResponde404() throws Exception {
        doThrow(new RecursoNoEncontradoException("Administrador no encontrado: 9")).when(service).eliminar(9L);
        mvc.perform(delete("/api/administradores/9")).andExpect(status().isNotFound());
    }
}

package com.sena.biblioteca.service;

import com.sena.biblioteca.dto.LectorRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.repository.LectorRepository;
import com.sena.biblioteca.repository.PrestamoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LectorServiceTest {
    @Mock LectorRepository repository;
    @Mock PrestamoRepository prestamoRepository;
    @InjectMocks LectorService service;

    private final LectorRequest request = new LectorRequest("Laura Gómez", "laura@example.com", "1020");

    @Test
    void listarDevuelveLectores() {
        when(repository.findAll()).thenReturn(List.of(new Lector("A", "a@x.com", "1")));
        assertThat(service.listar()).hasSize(1);
    }

    @Test
    void crearGuardaLector() {
        when(repository.save(any(Lector.class))).thenAnswer(i -> i.getArgument(0));
        Lector lector = service.crear(request);
        assertThat(lector.getNombre()).isEqualTo("Laura Gómez");
        assertThat(lector.getDocumento()).isEqualTo("1020");
    }

    @Test
    void crearConCorreoDuplicadoLanzaConflicto() {
        when(repository.existsByCorreo("laura@example.com")).thenReturn(true);
        assertThatThrownBy(() -> service.crear(request)).hasMessageContaining("correo");
        verify(repository, never()).save(any());
    }

    @Test
    void crearConDocumentoDuplicadoLanzaConflicto() {
        when(repository.existsByDocumento("1020")).thenReturn(true);
        assertThatThrownBy(() -> service.crear(request)).hasMessageContaining("documento");
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(repository.findById(5L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(5L)).isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void actualizarModificaDatos() {
        Lector existente = new Lector("Viejo", "v@x.com", "1");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        Lector lector = service.actualizar(1L, request);

        assertThat(lector.getCorreo()).isEqualTo("laura@example.com");
    }

    @Test
    void actualizarConCorreoDeOtroLanzaConflicto() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Lector("V", "v@x.com", "1")));
        when(repository.existsByCorreoAndIdNot("laura@example.com", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.actualizar(1L, request)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void actualizarConDocumentoDeOtroLanzaConflicto() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Lector("V", "v@x.com", "1")));
        when(repository.existsByDocumentoAndIdNot("1020", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.actualizar(1L, request)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void eliminarLectorSinPrestamos() {
        Lector lector = new Lector("A", "a@x.com", "1");
        when(repository.findById(1L)).thenReturn(Optional.of(lector));
        service.eliminar(1L);
        verify(repository).delete(lector);
    }

    @Test
    void eliminarLectorConPrestamosLanzaConflicto() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Lector("A", "a@x.com", "1")));
        when(prestamoRepository.existsByLectorId(1L)).thenReturn(true);
        assertThatThrownBy(() -> service.eliminar(1L)).isInstanceOf(ConflictoException.class);
        verify(repository, never()).delete(any());
    }
}

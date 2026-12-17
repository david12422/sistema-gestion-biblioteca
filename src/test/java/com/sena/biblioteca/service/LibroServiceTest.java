package com.sena.biblioteca.service;

import com.sena.biblioteca.dto.LibroRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.repository.LibroRepository;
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
class LibroServiceTest {
    @Mock LibroRepository libroRepository;
    @Mock PrestamoRepository prestamoRepository;
    @InjectMocks LibroService service;

    private final LibroRequest request = new LibroRequest("Cien años de soledad", "García Márquez", "Novela", "978");

    @Test
    void listarDevuelveTodosLosLibros() {
        when(libroRepository.findAll()).thenReturn(List.of(new Libro(), new Libro()));
        assertThat(service.listar()).hasSize(2);
    }

    @Test
    void listarDisponiblesSoloDevuelveLibrosDisponibles() {
        when(libroRepository.findByDisponibleTrue()).thenReturn(List.of(new Libro()));
        assertThat(service.listarDisponibles()).hasSize(1);
        verify(libroRepository, never()).findAll();
    }

    @Test
    void crearGuardaLibroDisponible() {
        when(libroRepository.existsByIsbn("978")).thenReturn(false);
        when(libroRepository.save(any(Libro.class))).thenAnswer(i -> i.getArgument(0));

        Libro libro = service.crear(request);

        assertThat(libro.getTitulo()).isEqualTo("Cien años de soledad");
        assertThat(libro.getIsbn()).isEqualTo("978");
        assertThat(libro.isDisponible()).isTrue();
    }

    @Test
    void crearConIsbnVacioLoGuardaComoNulo() {
        when(libroRepository.save(any(Libro.class))).thenAnswer(i -> i.getArgument(0));
        Libro libro = service.crear(new LibroRequest("T", "A", "C", "  "));
        assertThat(libro.getIsbn()).isNull();
        verify(libroRepository, never()).existsByIsbn(any());
    }

    @Test
    void crearConIsbnDuplicadoLanzaConflicto() {
        when(libroRepository.existsByIsbn("978")).thenReturn(true);
        assertThatThrownBy(() -> service.crear(request)).isInstanceOf(ConflictoException.class);
        verify(libroRepository, never()).save(any());
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(libroRepository.findById(99L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(99L))
            .isInstanceOf(RecursoNoEncontradoException.class)
            .hasMessageContaining("99");
    }

    @Test
    void actualizarModificaLosDatos() {
        Libro existente = new Libro();
        when(libroRepository.findById(1L)).thenReturn(Optional.of(existente));
        when(libroRepository.existsByIsbnAndIdNot("978", 1L)).thenReturn(false);
        when(libroRepository.save(existente)).thenReturn(existente);

        Libro libro = service.actualizar(1L, request);

        assertThat(libro.getAutor()).isEqualTo("García Márquez");
    }

    @Test
    void actualizarConIsbnDeOtroLibroLanzaConflicto() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro()));
        when(libroRepository.existsByIsbnAndIdNot("978", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.actualizar(1L, request)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void eliminarLibroSinPrestamos() {
        Libro libro = new Libro();
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        service.eliminar(1L);
        verify(libroRepository).delete(libro);
    }

    @Test
    void eliminarLibroConPrestamoActivoLanzaConflicto() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro()));
        when(prestamoRepository.existsByLibroIdAndDevueltoFalse(1L)).thenReturn(true);
        assertThatThrownBy(() -> service.eliminar(1L)).hasMessageContaining("préstamo activo");
        verify(libroRepository, never()).delete(any());
    }

    @Test
    void eliminarLibroConHistorialLanzaConflicto() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(new Libro()));
        when(prestamoRepository.existsByLibroId(1L)).thenReturn(true);
        assertThatThrownBy(() -> service.eliminar(1L)).hasMessageContaining("historial");
    }
}

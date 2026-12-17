package com.sena.biblioteca.service;

import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.model.Prestamo;
import com.sena.biblioteca.repository.LectorRepository;
import com.sena.biblioteca.repository.LibroRepository;
import com.sena.biblioteca.repository.PrestamoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PrestamoServiceTest {
    @Mock PrestamoRepository prestamoRepository;
    @Mock LibroRepository libroRepository;
    @Mock LectorRepository lectorRepository;
    @InjectMocks PrestamoService service;

    private Libro libro;
    private Lector lector;

    @BeforeEach
    void preparar() {
        libro = new Libro();
        libro.setTitulo("Rayuela");
        lector = new Lector("Laura", "laura@example.com", "1020");
    }

    @Test
    void listarDevuelvePrestamos() {
        when(prestamoRepository.findAll()).thenReturn(List.of(new Prestamo(libro, lector)));
        assertThat(service.listar()).hasSize(1);
    }

    @Test
    void listarActivosDevuelvePrestamosNoDevueltos() {
        when(prestamoRepository.findByDevueltoFalse()).thenReturn(List.of(new Prestamo(libro, lector)));
        assertThat(service.listarActivos()).allMatch(p -> !p.isDevuelto());
    }

    @Test
    void listarPorLectorDevuelveSusPrestamos() {
        when(lectorRepository.existsById(1L)).thenReturn(true);
        when(prestamoRepository.findByLectorId(1L)).thenReturn(List.of(new Prestamo(libro, lector)));
        assertThat(service.listarPorLector(1L)).hasSize(1);
    }

    @Test
    void listarPorLectorInexistenteLanzaNoEncontrado() {
        when(lectorRepository.existsById(9L)).thenReturn(false);
        assertThatThrownBy(() -> service.listarPorLector(9L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(prestamoRepository, never()).findByLectorId(any());
    }

    @Test
    void crearPrestamoMarcaLibroNoDisponible() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(lectorRepository.findById(1L)).thenReturn(Optional.of(lector));
        when(prestamoRepository.save(any(Prestamo.class))).thenAnswer(i -> i.getArgument(0));

        Prestamo prestamo = service.crear(1L, 1L);

        assertThat(libro.isDisponible()).isFalse();
        assertThat(prestamo.getLector()).isSameAs(lector);
        assertThat(prestamo.getFechaPrestamo()).isEqualTo(LocalDate.now());
        assertThat(prestamo.isDevuelto()).isFalse();
    }

    @Test
    void crearConLibroNoDisponibleLanzaConflicto() {
        libro.setDisponible(false);
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(lectorRepository.findById(1L)).thenReturn(Optional.of(lector));
        assertThatThrownBy(() -> service.crear(1L, 1L)).isInstanceOf(ConflictoException.class);
        verify(prestamoRepository, never()).save(any());
    }

    @Test
    void crearConPrestamoActivoLanzaConflicto() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(lectorRepository.findById(1L)).thenReturn(Optional.of(lector));
        when(prestamoRepository.existsByLibroIdAndDevueltoFalse(1L)).thenReturn(true);
        assertThatThrownBy(() -> service.crear(1L, 1L)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void crearConLibroInexistenteLanzaNoEncontrado() {
        when(libroRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.crear(9L, 1L)).hasMessageContaining("Libro");
    }

    @Test
    void crearConLectorInexistenteLanzaNoEncontrado() {
        when(libroRepository.findById(1L)).thenReturn(Optional.of(libro));
        when(lectorRepository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.crear(1L, 9L)).hasMessageContaining("Lector");
    }

    @Test
    void devolverRegistraFechaYLiberaLibro() {
        libro.setDisponible(false);
        Prestamo prestamo = new Prestamo(libro, lector);
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));
        when(prestamoRepository.save(prestamo)).thenReturn(prestamo);

        Prestamo resultado = service.devolver(1L);

        assertThat(resultado.isDevuelto()).isTrue();
        assertThat(resultado.getFechaDevolucion()).isEqualTo(LocalDate.now());
        assertThat(libro.isDisponible()).isTrue();
    }

    @Test
    void devolverDosVecesLanzaConflicto() {
        Prestamo prestamo = new Prestamo(libro, lector);
        prestamo.registrarDevolucion();
        when(prestamoRepository.findById(1L)).thenReturn(Optional.of(prestamo));
        assertThatThrownBy(() -> service.devolver(1L)).hasMessageContaining("ya fue devuelto");
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(prestamoRepository.findById(7L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(7L)).isInstanceOf(RecursoNoEncontradoException.class);
    }
}

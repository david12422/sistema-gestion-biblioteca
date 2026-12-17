package com.sena.biblioteca;

import static org.assertj.core.api.Assertions.assertThat;

import com.sena.biblioteca.model.Lector;
import com.sena.biblioteca.model.Libro;
import com.sena.biblioteca.repository.AdministradorRepository;
import com.sena.biblioteca.repository.LectorRepository;
import com.sena.biblioteca.repository.LibroRepository;
import com.sena.biblioteca.repository.PrestamoRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

/** Verifica que data.sql cargue los datos de ejemplo y que los IDs nuevos no choquen con ellos. */
@SpringBootTest
@Transactional
class DatosInicialesTest {
    @Autowired
    private LibroRepository libroRepository;

    @Autowired
    private LectorRepository lectorRepository;

    @Autowired
    private AdministradorRepository administradorRepository;

    @Autowired
    private PrestamoRepository prestamoRepository;

    @Test
    void cargaLosDatosDeEjemplo() {
        assertThat(libroRepository.count()).isEqualTo(7);
        assertThat(lectorRepository.count()).isEqualTo(4);
        assertThat(administradorRepository.count()).isEqualTo(2);
        assertThat(prestamoRepository.count()).isEqualTo(4);
    }

    @Test
    void losLibrosPrestadosNoEstanDisponibles() {
        assertThat(prestamoRepository.findByDevueltoFalse()).hasSize(2);
        assertThat(libroRepository.findByDisponibleTrue()).hasSize(5);
    }

    @Test
    void conservaLasTildes() {
        assertThat(libroRepository.findById(1L)).get()
            .extracting(Libro::getTitulo).isEqualTo("Cien años de soledad");
    }

    @Test
    void losRegistrosNuevosContinuanDespuesDeLosDatos() {
        Libro libro = new Libro();
        libro.setTitulo("Nuevo");
        libro.setAutor("Autor");
        libro.setCategoria("Prueba");
        assertThat(libroRepository.save(libro).getId()).isEqualTo(8L);

        Lector lector = lectorRepository.save(new Lector("Nuevo", "nuevo@example.com", "999"));
        assertThat(lector.getId()).isEqualTo(7L);
    }
}

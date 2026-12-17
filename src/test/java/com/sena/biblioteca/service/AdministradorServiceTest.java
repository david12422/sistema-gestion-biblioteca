package com.sena.biblioteca.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sena.biblioteca.dto.AdministradorRequest;
import com.sena.biblioteca.exception.ConflictoException;
import com.sena.biblioteca.exception.RecursoNoEncontradoException;
import com.sena.biblioteca.model.Administrador;
import com.sena.biblioteca.repository.AdministradorRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AdministradorServiceTest {
    @Mock
    private AdministradorRepository repository;

    @InjectMocks
    private AdministradorService service;

    private final AdministradorRequest request =
        new AdministradorRequest("Ana Gómez", "ana@example.com", "Coordinadora");

    @Test
    void listarDevuelveAdministradores() {
        when(repository.findAll()).thenReturn(List.of(new Administrador("Ana", "a@x.com", "Jefe")));
        assertThat(service.listar()).hasSize(1);
    }

    @Test
    void crearGuardaAdministrador() {
        when(repository.save(any(Administrador.class))).thenAnswer(i -> i.getArgument(0));
        Administrador administrador = service.crear(request);
        assertThat(administrador.getNombre()).isEqualTo("Ana Gómez");
        assertThat(administrador.getCargo()).isEqualTo("Coordinadora");
    }

    @Test
    void crearConCorreoDuplicadoLanzaConflicto() {
        when(repository.existsByCorreo("ana@example.com")).thenReturn(true);
        assertThatThrownBy(() -> service.crear(request)).isInstanceOf(ConflictoException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void obtenerInexistenteLanzaNoEncontrado() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.obtener(9L))
            .isInstanceOf(RecursoNoEncontradoException.class)
            .hasMessageContaining("9");
    }

    @Test
    void actualizarModificaDatos() {
        Administrador existente = new Administrador("Viejo", "v@x.com", "Auxiliar");
        when(repository.findById(1L)).thenReturn(Optional.of(existente));
        when(repository.save(existente)).thenReturn(existente);

        Administrador administrador = service.actualizar(1L, request);

        assertThat(administrador.getCorreo()).isEqualTo("ana@example.com");
        assertThat(administrador.getCargo()).isEqualTo("Coordinadora");
    }

    @Test
    void actualizarConCorreoDeOtroLanzaConflicto() {
        when(repository.findById(1L)).thenReturn(Optional.of(new Administrador("V", "v@x.com", "A")));
        when(repository.existsByCorreoAndIdNot("ana@example.com", 1L)).thenReturn(true);
        assertThatThrownBy(() -> service.actualizar(1L, request)).isInstanceOf(ConflictoException.class);
    }

    @Test
    void eliminarBorraAdministrador() {
        Administrador administrador = new Administrador("Ana", "a@x.com", "Jefe");
        when(repository.findById(1L)).thenReturn(Optional.of(administrador));
        service.eliminar(1L);
        verify(repository).delete(administrador);
    }

    @Test
    void eliminarInexistenteLanzaNoEncontrado() {
        when(repository.findById(9L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.eliminar(9L)).isInstanceOf(RecursoNoEncontradoException.class);
        verify(repository, never()).delete(any());
    }
}

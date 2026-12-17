package com.sena.biblioteca.model;

import org.junit.jupiter.api.Test;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/** Verifica que cada subclase de Persona responde de forma distinta al mismo mensaje. */
class PolimorfismoTest {
    @Test
    void cadaPersonaDescribeSuRol() {
        List<Persona> personas = List.of(
            new Lector("Laura", "laura@example.com", "1020"),
            new Administrador("Carlos", "carlos@example.com", "Coordinador"));

        assertThat(personas.get(0).mostrarInformacion()).isEqualTo("Lector: Laura (laura@example.com)");
        assertThat(personas.get(1).mostrarInformacion()).isEqualTo("Administrador: Carlos - Coordinador");
    }
}

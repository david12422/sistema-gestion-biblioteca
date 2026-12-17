package com.sena.biblioteca.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

/** Herencia: persona encargada de administrar la biblioteca. */
@Entity
@Table(name = "administradores")
public class Administrador extends Persona {
    protected Administrador() {
    }

    public Administrador(String nombre) {
        super(nombre);
    }

    @Override
    public String mostrarInformacion() {
        return "Administrador: " + getNombre();
    }
}

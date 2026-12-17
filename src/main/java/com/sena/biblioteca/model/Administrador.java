package com.sena.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Herencia: persona encargada de administrar la biblioteca. */
@Entity
@Table(name = "administradores")
public class Administrador extends Persona {
    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String correo;

    @NotBlank
    @Column(nullable = false, length = 60)
    private String cargo;

    protected Administrador() {
    }

    public Administrador(String nombre, String correo, String cargo) {
        super(nombre);
        this.correo = correo;
        this.cargo = cargo;
    }

    @Override
    public String mostrarInformacion() {
        return "Administrador: " + getNombre() + " - " + cargo;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }
}

package com.sena.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/** Herencia: persona registrada que puede tomar libros en préstamo. */
@Entity
@Table(name = "lectores")
public class Lector extends Persona {
    @NotBlank
    @Email
    @Column(nullable = false, unique = true)
    private String correo;

    @NotBlank
    @Column(nullable = false, unique = true, length = 30)
    private String documento;

    protected Lector() {
    }

    public Lector(String nombre, String correo, String documento) {
        super(nombre);
        this.correo = correo;
        this.documento = documento;
    }

    @Override
    public String mostrarInformacion() {
        return "Lector: " + getNombre() + " (" + correo + ")";
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }

    public String getDocumento() {
        return documento;
    }

    public void setDocumento(String documento) {
        this.documento = documento;
    }
}

package com.sena.biblioteca.model;

import jakarta.persistence.*;

@Entity
@Table(name = "personas")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Persona {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nombre;

    protected Persona() {}

    protected Persona(String nombre) {
        this.nombre = nombre;
    }

    /** Polimorfismo: cada subclase muestra su información de forma distinta. */
    public abstract String mostrarInformacion();

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
}

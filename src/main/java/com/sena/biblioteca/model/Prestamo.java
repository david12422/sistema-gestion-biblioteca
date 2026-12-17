package com.sena.biblioteca.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "prestamos")
public class Prestamo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "libro_id")
    private Libro libro;

    @ManyToOne(optional = false)
    @JoinColumn(name = "lector_id")
    private Lector lector;

    @Column(nullable = false)
    private LocalDate fechaPrestamo;

    private LocalDate fechaDevolucion;

    @Column(nullable = false)
    private boolean devuelto = false;

    protected Prestamo() {}

    public Prestamo(Libro libro, Lector lector) {
        this.libro = libro;
        this.lector = lector;
        this.fechaPrestamo = LocalDate.now();
        this.devuelto = false;
    }

    public Long getId() { return id; }
    public Libro getLibro() { return libro; }
    public Lector getLector() { return lector; }
    public LocalDate getFechaPrestamo() { return fechaPrestamo; }
    public LocalDate getFechaDevolucion() { return fechaDevolucion; }
    public boolean isDevuelto() { return devuelto; }
    public void registrarDevolucion() {
        this.devuelto = true;
        this.fechaDevolucion = LocalDate.now();
    }
}

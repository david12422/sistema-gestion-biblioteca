package com.sena.biblioteca.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

/** Préstamo de un libro a un lector, con su fecha de préstamo y de devolución. */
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

    protected Prestamo() {
    }

    public Prestamo(Libro libro, Lector lector) {
        this.libro = libro;
        this.lector = lector;
        this.fechaPrestamo = LocalDate.now();
        this.devuelto = false;
    }

    public Long getId() {
        return id;
    }

    public Libro getLibro() {
        return libro;
    }

    public Lector getLector() {
        return lector;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public boolean isDevuelto() {
        return devuelto;
    }

    /** Marca el préstamo como devuelto con la fecha de hoy. */
    public void registrarDevolucion() {
        this.devuelto = true;
        this.fechaDevolucion = LocalDate.now();
    }
}

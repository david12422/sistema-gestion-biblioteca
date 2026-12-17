package com.sena.biblioteca.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos de entrada para crear o actualizar un libro. */
public record LibroRequest(
    @NotBlank @Size(max = 150) String titulo,
    @NotBlank @Size(max = 100) String autor,
    @NotBlank @Size(max = 60) String categoria,
    @Size(max = 30) String isbn
) {}

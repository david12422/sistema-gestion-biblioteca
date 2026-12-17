# Ejercicios de programación orientada a objetos

Tres ejercicios independientes en Java que aplican los pilares de la POO con el tema de la biblioteca. No forman parte de la API: están fuera de `src/` para que Maven no los compile.

| Ejercicio | Pilar | Qué muestra |
|---|---|---|
| [Ejercicio 1](Ejercicio1_Encapsulamiento/Ejercicio1.java) | Encapsulamiento | `Libro` con atributos privados; solo `prestarLibro()` y `devolverLibro()` modifican la cantidad disponible. |
| [Ejercicio 2](Ejercicio2_Herencia/Ejercicio2.java) | Herencia | `Lector` y `Administrador` heredan de `Persona` y reutilizan su constructor con `super`. |
| [Ejercicio 3](Ejercicio3_Polimorfismo/Ejercicio3.java) | Abstracción y polimorfismo | `Usuario` es abstracta; cada subclase implementa `realizarActividad()` de forma distinta y se recorren en un mismo arreglo. |

## Ejecutar
Desde esta carpeta, por ejemplo para el ejercicio 1:

```bash
javac -encoding UTF-8 Ejercicio1_Encapsulamiento/Ejercicio1.java
java -cp Ejercicio1_Encapsulamiento Ejercicio1
```

Cada ejercicio declara sus propias clases (`Lector`, `Administrador`, etc.), así que se compila por separado.

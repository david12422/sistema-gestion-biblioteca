# Checklists de revisión

**Fecha de revisión:** 2026-12-16
**Versión revisada:** rama `main`, después de integrar `feature/pruebas-controladores`

Estados: ✅ cumple · ❌ no cumple · ⏳ pendiente de verificar

## 1. Checklist de diseño (UML y modelo)

| N.º | Criterio | Estado | Evidencia u observación |
|---|---|---|---|
| D-01 | Cada clase tiene una sola responsabilidad (SOLID: S) | ✅ | Entidades en `model`, reglas en `service`, acceso a datos en `repository` y HTTP en `controller`. |
| D-02 | Abstracción: existe una clase abstracta con los atributos comunes | ✅ | `Persona` es `abstract`, con `id` y `nombre`. |
| D-03 | Herencia: las clases hijas extienden la clase base | ✅ | `Lector` y `Administrador` extienden `Persona` (estrategia JPA `JOINED`). |
| D-04 | Polimorfismo: las clases hijas sobrescriben un método común | ✅ | `mostrarInformacion()`, verificado en `PolimorfismoTest`. |
| D-05 | Encapsulamiento: atributos privados con acceso por métodos | ✅ | Todas las entidades; Checkstyle (`VisibilityModifier`) lo verifica. |
| D-06 | Las clases hijas pueden reemplazar a la clase base (SOLID: L) | ✅ | `PolimorfismoTest` usa una `List<Persona>` con ambos tipos. |
| D-07 | El modelo se puede extender sin modificar el código existente (SOLID: O) | ✅ | Un nuevo rol solo requiere otra subclase de `Persona`. |
| D-08 | Las relaciones entre entidades son correctas | ✅ | `Prestamo` → `Libro` y `Prestamo` → `Lector`, ambas `@ManyToOne` obligatorias. |
| D-09 | Bajo acoplamiento: cada capa depende solo de la capa inferior, por interfaces (SOLID: D) | ✅ | Los servicios reciben las interfaces `JpaRepository` por constructor. |
| D-10 | Interfaces pequeñas y específicas (SOLID: I) | ✅ | Un repositorio por entidad, con solo las consultas que se usan. |
| D-11 | Todas las entidades del modelo se usan en la API | ❌ | `Administrador` existe como entidad, pero no tiene repositorio, servicio ni endpoints. |
| D-12 | El diagrama UML coincide con el código | ✅ | El diagrama actualizado (`docs/diseno/diagrama-clases.png`) refleja el modelo final. El diagrama inicial (`diagrama-uml.pdf`) se conserva como registro del diseño original; sus diferencias están en la sección 3. |

**Resultado:** 11 de 12 cumplen (91,7 %).

## 2. Checklist de código

| N.º | Criterio | Estado | Evidencia u observación |
|---|---|---|---|
| C-01 | El código cumple el estándar (0 alertas de Checkstyle) | ✅ | `docs/evidencias/checkstyle-despues.txt` |
| C-02 | Los nombres son claros, descriptivos y consistentes | ✅ | Nombres en español: `listarDisponibles`, `registrarDevolucion`, etc. |
| C-03 | Las importaciones son explícitas | ✅ | Regla `AvoidStarImport` sin alertas. |
| C-04 | Las clases públicas tienen comentarios útiles | ✅ | Regla `MissingJavadocType` sin alertas. |
| C-05 | Los controladores no contienen lógica de negocio | ✅ | Cada método del controlador delega en una sola llamada al servicio. |
| C-06 | Los datos de entrada se validan | ✅ | `@Valid` en los controladores; `@NotBlank`, `@Size` y `@Email` en los DTO. |
| C-07 | Existen excepciones personalizadas y un manejador central | ✅ | `ConflictoException`, `RecursoNoEncontradoException` y `GlobalExceptionHandler`. |
| C-08 | Ningún error previsible devuelve 500 | ✅ | Casos negativos CP-05 a CP-09, CP-14, CP-15, CP-17, CP-18 y CP-22 a CP-26, CP-29 y CP-33. |
| C-09 | Las operaciones que modifican varias entidades son transaccionales | ✅ | `@Transactional` en `crear` y `devolver` de préstamos y en las eliminaciones. |
| C-10 | Cada servicio tiene pruebas unitarias | ✅ | `LibroServiceTest`, `LectorServiceTest` y `PrestamoServiceTest` (33 pruebas). |
| C-11 | Cada controlador tiene pruebas de la capa web | ✅ | `LibroControllerTest`, `LectorControllerTest` y `PrestamoControllerTest` (36 pruebas con MockMvc); capa `controller` con 100 % de cobertura. |
| C-12 | No hay credenciales reales en el repositorio | ✅ | Solo el usuario `sa` sin contraseña de la base H2 en memoria, de uso local. |
| C-13 | `.gitignore` excluye los archivos generados | ✅ | `target/`, `.idea/`, `.vscode/` y `*.log`. |

**Resultado:** 13 de 13 cumplen (100 %).

## 3. Comparación del diagrama UML con el código
Diagrama revisado: `docs/diseno/diagrama-uml.pdf`. Estas diferencias se corrigieron en el diagrama actualizado, `docs/diseno/diagrama-clases.png`, generado desde `diagrama-clases.puml`.

| Clase | Diagrama UML | Código | Coincide |
|---|---|---|---|
| `Persona` | Abstracta; `nombre`, `documento`; `mostrarInformacion(): void` | Abstracta; `id`, `nombre`; `mostrarInformacion(): String` | Parcial: `documento` está en `Lector` |
| `Lector` | Hereda de `Persona`; `correo`; `consultarLibros()` | Hereda de `Persona`; `correo`, `documento` | Parcial: no existe `consultarLibros()` |
| `Administrador` | Hereda de `Persona`; `cargo`; `gestionarBiblioteca()` | Hereda de `Persona`; sin atributos propios | No: faltan `cargo` y `gestionarBiblioteca()` |
| `Libro` | `titulo`, `autor`, `cantidadDisponible: int`; `prestarLibro()`, `devolverLibro()` | `id`, `titulo`, `autor`, `categoria`, `isbn`, `disponible: boolean` | Parcial: un ejemplar por libro; prestar y devolver están en `PrestamoService` |
| `Prestamo` | `fechaPrestamo`, `fechaDevolucion: Date`, `estado: String`; `registrarPrestamo()`, `registrarDevolucion()` | `fechaPrestamo`, `fechaDevolucion: LocalDate`, `devuelto: boolean`; `registrarDevolucion()` | Parcial: el préstamo se registra en el constructor |
| Relaciones | `Lector` 1 — 0..* `Prestamo`; `Libro` 1 — 0..* `Prestamo` | `@ManyToOne` de `Prestamo` a `Lector` y a `Libro` | Sí |
| Herencia | `Lector` y `Administrador` heredan de `Persona` abstracta | Igual | Sí |

El diagrama refleja el diseño inicial, el de los ejercicios POO. Durante el desarrollo de la API, el modelo cambió: la disponibilidad pasó a ser un valor por libro y la lógica de préstamo pasó a la capa de servicios.

## Resumen

| Checklist | Cumplen | Total | Porcentaje |
|---|---|---|---|
| Diseño | 11 | 12 | 91,7 % |
| Código | 13 | 13 | 100 % |
| **Total** | **24** | **25** | **96,0 %** |

## Acciones pendientes
1. **D-11:** agregar el CRUD de administradores, o documentar que `Administrador` solo existe para demostrar la herencia.

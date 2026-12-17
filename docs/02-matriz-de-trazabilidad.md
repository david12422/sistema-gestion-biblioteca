# Matriz de trazabilidad

Relaciona cada requisito con el código que lo implementa y con las pruebas que lo verifican. Las pruebas unitarias están en `src/test/java/com/sena/biblioteca/` y los casos funcionales (CP) en `postman/Biblioteca.postman_collection.json`, descritos en `04-casos-de-prueba.md`.

**Fecha:** 2026-12-16

## Requisitos funcionales

| ID | Requisito | Endpoint | Controlador / servicio | Pruebas unitarias | Casos Postman |
|---|---|---|---|---|---|
| RF-01 | Registrar libros | `POST /api/libros` | `LibroController.crear` / `LibroService.crear` | `LibroServiceTest.crearGuardaLibroDisponible`, `crearConIsbnVacioLoGuardaComoNulo`, `crearConIsbnDuplicadoLanzaConflicto`; `LibroControllerTest.crearValidoResponde201` | CP-01, CP-07, CP-27 |
| RF-02 | Consultar libros (todos, por ID y solo disponibles) | `GET /api/libros`, `GET /api/libros/{id}`, `GET /api/libros/disponibles` | `LibroController.listar`, `obtener`, `listarDisponibles` / `LibroService` | `LibroServiceTest.listarDevuelveTodosLosLibros`, `listarDisponiblesSoloDevuelveLibrosDisponibles`, `obtenerInexistenteLanzaNoEncontrado`; `LibroControllerTest.listarResponde200`, `listarDisponiblesResponde200`, `libroInexistenteResponde404` | CP-02, CP-03, CP-08, CP-30 |
| RF-03 | Actualizar libros | `PUT /api/libros/{id}` | `LibroController.actualizar` / `LibroService.actualizar` | `LibroServiceTest.actualizarModificaLosDatos`, `actualizarConIsbnDeOtroLibroLanzaConflicto` | CP-04 |
| RF-04 | Eliminar libros | `DELETE /api/libros/{id}` | `LibroController.eliminar` / `LibroService.eliminar` | `LibroServiceTest.eliminarLibroSinPrestamos`, `eliminarLibroConPrestamoActivoLanzaConflicto`, `eliminarLibroConHistorialLanzaConflicto`; `LibroControllerTest.eliminarResponde204`, `eliminarConPrestamoActivoResponde409` | CP-18, CP-25, CP-28 |
| RF-05 | Registrar y administrar lectores | `POST`, `GET`, `PUT`, `DELETE /api/lectores` | `LectorController` / `LectorService` | `LectorServiceTest` (10 pruebas); `LectorControllerTest` (12 pruebas) | CP-10 a CP-15, CP-26 |
| RF-06 | Gestionar préstamos y devoluciones | `POST /api/prestamos`, `PUT /api/prestamos/{id}/devolver`, `GET /api/prestamos`, `GET /api/prestamos/{id}` | `PrestamoController` / `PrestamoService.crear`, `devolver`, `listar`, `obtener` | `PrestamoServiceTest.crearPrestamoMarcaLibroNoDisponible`, `devolverRegistraFechaYLiberaLibro`, `devolverDosVecesLanzaConflicto`, `listarDevuelvePrestamos`, `obtenerInexistenteLanzaNoEncontrado`, `crearConLibroInexistenteLanzaNoEncontrado`, `crearConLectorInexistenteLanzaNoEncontrado`; `PrestamoControllerTest.crearResponde201`, `devolverResponde200`, `devolverDosVecesResponde409` | CP-16, CP-19 a CP-22, CP-24 |
| RF-07 | Validar la disponibilidad de los libros | `POST /api/prestamos` | `PrestamoService.crear` | `PrestamoServiceTest.crearConLibroNoDisponibleLanzaConflicto`, `crearConPrestamoActivoLanzaConflicto` | CP-17 |
| RF-08 | Consultar préstamos (activos y por lector) | `GET /api/prestamos/activos`, `GET /api/prestamos/lector/{lectorId}` | `PrestamoController.listarActivos`, `listarPorLector` / `PrestamoService` | `PrestamoServiceTest.listarActivosDevuelvePrestamosNoDevueltos`, `listarPorLectorDevuelveSusPrestamos`, `listarPorLectorInexistenteLanzaNoEncontrado`; `PrestamoControllerTest.listarActivosResponde200`, `listarPorLectorResponde200` | CP-31, CP-32, CP-33 |
| RF-09 | Administrar los administradores de la biblioteca (registrar, consultar, actualizar y eliminar) | `POST`, `GET`, `PUT`, `DELETE /api/administradores` | `AdministradorController` / `AdministradorService` | `AdministradorServiceTest` (8 pruebas); `AdministradorControllerTest` (10 pruebas) | CP-34 a CP-41 |

## Requisitos no funcionales

| ID | Requisito | Implementación | Pruebas unitarias | Casos Postman |
|---|---|---|---|---|
| RNF-01 | Validar los datos de entrada (`@Valid`, `@NotBlank`, `@Size`, `@Email`) | `LibroRequest`, `LectorRequest` | `LibroControllerTest.crearConCamposVaciosResponde400`, `tituloDeMasDe150CaracteresResponde400` | CP-05, CP-06, CP-14 |
| RNF-02 | Manejar los errores de forma centralizada con códigos HTTP correctos | `GlobalExceptionHandler`, `ConflictoException`, `RecursoNoEncontradoException` | `LibroControllerTest.jsonMalformadoResponde400`, `idNoNumericoResponde400`, `libroInexistenteResponde404`, `eliminarConPrestamoActivoResponde409`; `LectorControllerTest.restriccionDeBaseDeDatosResponde409`, `errorInesperadoResponde500SinDetallesInternos`, `metodoNoPermitidoResponde405`; `PrestamoControllerTest.crearSinParametrosResponde400` | CP-09, CP-23, CP-29 |
| RNF-03 | Evitar datos duplicados (ISBN, correo, documento) | `LibroService`, `LectorService` | `LibroServiceTest.crearConIsbnDuplicadoLanzaConflicto`; `LectorServiceTest.crearConCorreoDuplicadoLanzaConflicto`, `crearConDocumentoDuplicadoLanzaConflicto`, `actualizarConCorreoDeOtroLanzaConflicto`, `actualizarConDocumentoDeOtroLanzaConflicto` | CP-07, CP-15 |
| RNF-04 | Aplicar los cuatro pilares de la POO | `Persona` (abstracta), `Lector` y `Administrador` (herencia), `mostrarInformacion()` (polimorfismo), atributos privados (encapsulamiento) | `PolimorfismoTest.cadaPersonaDescribeSuRol` | — |
| RNF-05 | Documentar la API | springdoc-openapi, `OpenApiConfig` | `BibliotecaApplicationTests.contextoCargaCorrectamente` | Verificación manual de `/swagger-ui.html` |
| RNF-06 | Cumplir el estándar de codificación | `config/checkstyle/checkstyle.xml` | `mvn checkstyle:check` (0 alertas) | — |

## Cobertura de la matriz
- **Requisitos:** 15 (9 funcionales y 6 no funcionales). RF-09 no estaba en el plan original; se agregó para completar el modelo.
- **Requisitos con al menos una prueba automatizada:** 15 de 15 (100 %).
- **Casos de Postman asociados a un requisito:** 41 de 41.

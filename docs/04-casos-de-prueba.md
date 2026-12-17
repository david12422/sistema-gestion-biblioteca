# Casos de prueba funcionales

**Fecha de ejecución:** 2026-12-16
**Entorno:** aplicación local en `http://localhost:8080`, base H2 en memoria
**Herramienta:** colección `postman/Biblioteca.postman_collection.json`, ejecutada en orden
**Resultado:** 41 de 41 casos aprobados

Los valores `{libroId}`, `{lectorId}` y `{prestamoId}` se toman de las respuestas de CP-01, CP-10 y CP-16, y `{adminId}` de CP-34. El ISBN, el correo y el documento se generan en cada ejecución para que la colección se pueda repetir sin reiniciar la aplicación.

Tipos: **P** positiva · **N** negativa · **L** valor límite

## 1. Libros

| ID | Tipo | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-01 | P | Crear un libro | `POST /api/libros` con título, autor, categoría e ISBN | 201; `disponible: true` | 201; `disponible: true` | ✅ |
| CP-02 | P | Listar libros | `GET /api/libros` | 200; lista de libros | 200; lista | ✅ |
| CP-03 | P | Consultar un libro por ID | `GET /api/libros/{libroId}` | 200; el libro con ese ID | 200; ID correcto | ✅ |
| CP-04 | P | Actualizar un libro | `PUT /api/libros/{libroId}` con categoría "Realismo mágico" | 200; categoría actualizada | 200; categoría actualizada | ✅ |
| CP-05 | N | Crear un libro con campos vacíos | Título, autor y categoría vacíos | 400; mensaje que indica los campos | 400; mensaje con `titulo`, `autor`, `categoria` | ✅ |
| CP-06 | L | Título de 151 caracteres (máximo: 150) | Título de 151 caracteres | 400 | 400 | ✅ |
| CP-07 | N | ISBN duplicado | El mismo ISBN de CP-01 | 409 | 409 | ✅ |
| CP-08 | N | Libro inexistente | `GET /api/libros/999999` | 404 | 404 | ✅ |
| CP-09 | N | ID no numérico | `GET /api/libros/abc` | 400 | 400 | ✅ |

## 2. Lectores

| ID | Tipo | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-10 | P | Registrar un lector | `POST /api/lectores` con nombre, correo y documento | 201 | 201 | ✅ |
| CP-11 | P | Listar lectores | `GET /api/lectores` | 200 | 200 | ✅ |
| CP-12 | P | Consultar un lector por ID | `GET /api/lectores/{lectorId}` | 200 | 200 | ✅ |
| CP-13 | P | Actualizar un lector | `PUT /api/lectores/{lectorId}` con nombre "Laura Gómez Ruiz" | 200; nombre actualizado | 200; nombre actualizado | ✅ |
| CP-14 | N | Correo con formato inválido | `correo: "correo-malo"` | 400 | 400 | ✅ |
| CP-15 | N | Documento duplicado | El mismo documento de CP-10, con otro correo | 409 | 409 | ✅ |

## 3. Préstamos

| ID | Tipo | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-16 | P | Crear un préstamo | `POST /api/prestamos?libroId={libroId}&lectorId={lectorId}` | 201; el libro queda `disponible: false` | 201; `disponible: false` | ✅ |
| CP-17 | N | Prestar un libro ya prestado | La misma petición de CP-16 | 409 | 409 | ✅ |
| CP-18 | N | Eliminar un libro con préstamo activo | `DELETE /api/libros/{libroId}` | 409 | 409 | ✅ |
| CP-19 | P | Listar préstamos | `GET /api/prestamos` | 200 | 200 | ✅ |
| CP-20 | P | Consultar un préstamo por ID | `GET /api/prestamos/{prestamoId}` | 200 | 200 | ✅ |
| CP-21 | P | Registrar la devolución | `PUT /api/prestamos/{prestamoId}/devolver` | 200; `devuelto: true` y el libro `disponible: true` | 200; ambos valores correctos | ✅ |
| CP-22 | N | Devolver dos veces | La misma petición de CP-21 | 409 | 409 | ✅ |
| CP-23 | N | Préstamo sin parámetros | `POST /api/prestamos` | 400 | 400 | ✅ |
| CP-24 | N | Préstamo con un libro inexistente | `libroId=999999` | 404 | 404 | ✅ |

## 4. Eliminación

| ID | Tipo | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-25 | N | Eliminar un libro con historial de préstamos | `DELETE /api/libros/{libroId}` después de la devolución | 409 | 409 | ✅ |
| CP-26 | N | Eliminar un lector con préstamos | `DELETE /api/lectores/{lectorId}` | 409 | 409 | ✅ |
| CP-27 | P | Crear un libro temporal | `POST /api/libros` sin ISBN | 201 | 201 | ✅ |
| CP-28 | P | Eliminar un libro sin préstamos | `DELETE /api/libros/{libroTemp}` | 204 | 204 | ✅ |
| CP-29 | N | Ruta inexistente | `GET /api/no-existe` | 404 | 404 | ✅ |

## 5. Consultas

| ID | Tipo | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-30 | P | Listar libros disponibles | `GET /api/libros/disponibles` | 200; todos con `disponible: true` e incluye el libro devuelto | 200; correcto | ✅ |
| CP-31 | P | Listar préstamos activos | `GET /api/prestamos/activos` | 200; ninguno devuelto; no incluye el préstamo de CP-16 | 200; correcto | ✅ |
| CP-32 | P | Listar los préstamos de un lector | `GET /api/prestamos/lector/{lectorId}` | 200; un préstamo, del lector consultado | 200; correcto | ✅ |
| CP-33 | N | Préstamos de un lector inexistente | `GET /api/prestamos/lector/999999` | 404 | 404 | ✅ |

## 6. Administradores

| ID | Tipo | Descripción | Entrada | Resultado esperado | Resultado obtenido | Estado |
|---|---|---|---|---|---|---|
| CP-34 | P | Registrar un administrador | `POST /api/administradores` con nombre, correo y cargo "Coordinadora" | 201; cargo registrado | 201; cargo "Coordinadora" | ✅ |
| CP-35 | P | Listar administradores | `GET /api/administradores` | 200; incluye el administrador de CP-34 | 200; lo incluye | ✅ |
| CP-36 | P | Consultar un administrador por ID | `GET /api/administradores/{adminId}` | 200 | 200 | ✅ |
| CP-37 | P | Actualizar un administrador | `PUT /api/administradores/{adminId}` con cargo "Directora" | 200; cargo actualizado | 200; cargo "Directora" | ✅ |
| CP-38 | N | Administrador con cargo vacío | `cargo: ""` | 400; mensaje que indica el campo | 400; mensaje con `cargo` | ✅ |
| CP-39 | N | Correo de administrador duplicado | El mismo correo de CP-34 | 409 | 409 | ✅ |
| CP-40 | P | Eliminar un administrador | `DELETE /api/administradores/{adminId}` | 204 | 204 | ✅ |
| CP-41 | N | Consultar un administrador eliminado | `GET /api/administradores/{adminId}` después de CP-40 | 404 | 404 | ✅ |

## Resumen

| Tipo | Casos | Aprobados |
|---|---|---|
| Positivas | 22 | 22 |
| Negativas | 18 | 18 |
| Valor límite | 1 | 1 |
| **Total** | **41** | **41** |

## Pruebas unitarias
Además de estos casos, `mvn test` ejecuta 93 pruebas automatizadas, todas aprobadas:

| Clase de prueba | Pruebas | Qué verifica |
|---|---|---|
| `LibroServiceTest` | 11 | Reglas de libros: ISBN duplicado, disponibles y eliminación con préstamos |
| `LectorServiceTest` | 10 | Reglas de lectores: correo y documento duplicados, eliminación con préstamos |
| `PrestamoServiceTest` | 12 | Disponibilidad, devolución y consultas de préstamos |
| `LibroControllerTest` | 12 | CRUD de libros: códigos HTTP y validaciones con MockMvc |
| `LectorControllerTest` | 12 | CRUD de lectores, duplicados, error 500 sin detalles internos y método no permitido (405) |
| `PrestamoControllerTest` | 12 | Préstamos, devoluciones, consultas y parámetros faltantes o no numéricos |
| `AdministradorServiceTest` | 8 | Reglas de administradores: correo duplicado y registros inexistentes |
| `AdministradorControllerTest` | 10 | CRUD de administradores: códigos HTTP y validaciones con MockMvc |
| `PolimorfismoTest` | 1 | `mostrarInformacion()` en `Lector` y `Administrador` |
| `BibliotecaApplicationTests` | 1 | El contexto de Spring arranca |
| `DatosInicialesTest` | 4 | `data.sql`: carga de los datos de ejemplo, tildes y continuidad de los IDs |

# Informe final de calidad

**Proyecto:** Sistema de Gestión de Biblioteca
**Repositorio:** https://github.com/david12422/sistema-gestion-biblioteca
**Responsable:** david12422
**Fecha:** 2026-12-16
**Versión evaluada:** rama `main`

## 1. Resumen
La API cumple los 8 requisitos funcionales del plan de mejoramiento, incluye el CRUD de administradores y cumple los 7 criterios de aceptación del plan de calidad. Se ejecutaron 130 pruebas (89 unitarias y 41 funcionales), todas aprobadas. La cobertura de líneas es de 99,2 % en el proyecto y de 100 % en las capas de servicios, controladores y excepciones. Durante el proceso se encontraron y corrigieron 7 defectos de código y 4 no conformidades con el plan, y las alertas de análisis estático bajaron de 71 a 0. Quedan algunas acciones de mejora menores, descritas en la sección 8.

## 2. Métricas

| Métrica | Resultado | Meta | Estado |
|---|---|---|---|
| Cobertura de pruebas, capa de servicios (líneas) | 100 % (105 de 105) | ≥ 70 % | ✅ |
| Cobertura de pruebas, capa de servicios (ramas) | 94,7 % (36 de 38) | — | — |
| Cobertura de pruebas, proyecto completo (líneas) | 99,2 % | — | — |
| Pruebas unitarias ejecutadas y aprobadas | 89 de 89 | 100 % | ✅ |
| Casos funcionales ejecutados y aprobados | 41 de 41 | 100 % | ✅ |
| Defectos encontrados | 7 de código + 4 no conformidades | — | — |
| Defectos corregidos | 11 de 11 | 100 % | ✅ |
| Alertas de análisis estático (Checkstyle) | 71 antes → 0 después | 0 | ✅ |
| Cumplimiento de los checklists | 100 % (25 de 25) | ≥ 85 % | ✅ |
| Requisitos con pruebas (trazabilidad) | 15 de 15 | 100 % | ✅ |

### Cobertura por capa (JaCoCo)

| Capa | Instrucciones | Líneas |
|---|---|---|
| `service` | 100 % | 105 de 105 |
| `model` | 100 % | 71 de 71 |
| `exception` | 100 % | 24 de 24 |
| `controller` | 100 % | 37 de 37 |
| `dto`, `config` | 100 % | 8 de 8 |

Las únicas líneas sin cubrir del proyecto están en `BibliotecaApplication.main()`, el método que arranca la aplicación; se verifica con `BibliotecaApplicationTests`, que carga el contexto completo de Spring.

La capa `controller` subió de 35,6 % a 100 % al agregar `LectorControllerTest` y `PrestamoControllerTest` (rama `feature/pruebas-controladores`). Con esas pruebas, la capa `exception` también llegó a 100 %, porque ahora se prueban los errores 405 y 500 y las restricciones de la base de datos.

## 3. Defectos encontrados y corregidos
Se detectaron con pruebas negativas contra la API en ejecución. Antes de la corrección, todos devolvían **500 Internal Server Error**.

| ID | Defecto | Severidad | Antes | Después | Prueba que lo cubre |
|---|---|---|---|---|---|
| D-01 | Crear un libro con un ISBN duplicado | Media | 500 | 409 | CP-07, `crearConIsbnDuplicadoLanzaConflicto` |
| D-02 | Registrar un lector con un correo o documento duplicado | Media | 500 | 409 | CP-15, `crearConDocumentoDuplicadoLanzaConflicto` |
| D-03 | Eliminar un libro con historial de préstamos | Media | 500 | 409 | CP-25, `eliminarLibroConHistorialLanzaConflicto` |
| D-04 | Eliminar un lector con préstamos | Media | 500 | 409 | CP-26, `eliminarLectorConPrestamosLanzaConflicto` |
| D-05 | Enviar un JSON mal formado | Baja | 500 | 400 | `jsonMalformadoResponde400` |
| D-06 | Usar un ID no numérico o crear un préstamo sin parámetros | Baja | 500 | 400 | CP-09, CP-23, `idNoNumericoResponde400` |
| D-07 | Consultar una ruta inexistente | Baja | 500 | 404 | CP-29 |

**Causa:** el manejador global solo capturaba las excepciones propias y las de validación. Cualquier otra, incluidas las restricciones únicas de la base de datos, terminaba en el manejador genérico de errores.

**Corrección:** se agregaron validaciones de duplicados e historial en los servicios y nuevos manejadores en `GlobalExceptionHandler`. Commits `3134fa6` (servicios) y `f59d169` (manejador de errores).

## 4. No conformidades con el plan de mejoramiento

| ID | No conformidad | Corrección | Commit |
|---|---|---|---|
| NC-01 | No existía una consulta de libros disponibles (funcionalidad 2) | `GET /api/libros/disponibles` | `e56f2df` |
| NC-02 | Solo se podían listar todos los préstamos (funcionalidad 8) | `GET /api/prestamos/activos` y `GET /api/prestamos/lector/{lectorId}` | `e56f2df` |
| NC-03 | El método polimórfico se llamaba `descripcion()` y no `mostrarInformacion()` | Método renombrado | `6741a9d` |
| NC-04 | `Administrador` existía como entidad, pero no tenía repositorio, servicio ni endpoints (checklist D-11) | CRUD completo en `/api/administradores`, con validaciones, correo único, 18 pruebas unitarias y 8 casos de Postman | rama `feature/crud-administradores` |

## 5. Diseño
El diagrama UML inicial (`docs/diseno/diagrama-uml.pdf`) reflejaba el diseño de los ejercicios POO: coincidían las clases, la herencia y las relaciones, pero no varios atributos y métodos. Se actualizó el diagrama para que refleje el modelo final del código (`docs/diseno/diagrama-clases.png`, generado desde `diagrama-clases.puml`). El detalle de la comparación está en la sección 3 de los checklists.

## 6. Análisis estático

| Regla de Checkstyle | Antes | Después | Corrección |
|---|---|---|---|
| LeftCurly | 44 | 0 | Métodos de una línea reescritos en varias líneas |
| MissingJavadocType | 17 | 0 | Javadoc en todas las clases públicas |
| AvoidStarImport | 10 | 0 | Importaciones explícitas |
| **Total** | **71** | **0** | |

Checkstyle se ejecuta en cada `mvn test` y detiene la compilación si aparece una alerta nueva. Los reportes están en `docs/evidencias/`. Commits `2687309` (línea base) y `50c0008` (correcciones).

## 7. Criterios de aceptación

| N.º | Criterio | Resultado | Estado |
|---|---|---|---|
| CA-01 | Pruebas unitarias aprobadas: 100 % | 89 de 89 | ✅ |
| CA-02 | Cobertura de líneas en servicios ≥ 70 % | 100 % | ✅ |
| CA-03 | Casos de Postman aprobados: 100 % | 41 de 41 | ✅ |
| CA-04 | Alertas de Checkstyle: 0 | 0 | ✅ |
| CA-05 | Ningún error previsible devuelve 500 | 18 casos negativos correctos | ✅ |
| CA-06 | Requisitos con al menos una prueba: 100 % | 15 de 15 | ✅ |
| CA-07 | Cumplimiento de checklists ≥ 85 % | 100 % | ✅ |

## 8. Limitaciones y acciones de mejora
1. **Estrategia de ramas.** El plan de calidad define ramas `feature/*`, pero los primeros commits se hicieron directamente en `main`. La estrategia se empezó a aplicar con la rama `feature/pruebas-controladores` y se mantendrá en los próximos cambios.
2. **Persistencia.** La base H2 en memoria se reinicia con cada arranque. Para un uso real habría que pasar a una base persistente, como MySQL o PostgreSQL.

## 9. Conclusiones
- La API cumple los requisitos funcionales del plan y aplica los cuatro pilares de la POO: abstracción con `Persona`, encapsulamiento con atributos privados, herencia con `Lector` y `Administrador`, y polimorfismo con `mostrarInformacion()`.
- Las pruebas negativas fueron la actividad más útil del proceso: detectaron 7 defectos que las pruebas del caso feliz no mostraban.
- Las pruebas automatizadas, la cobertura y Checkstyle quedaron integrados en `mvn test`, así que cualquier cambio futuro que rompa una regla de negocio o el estándar de codificación se detecta antes de integrarlo.
- Las acciones pendientes son menores y no afectan el funcionamiento de la API.

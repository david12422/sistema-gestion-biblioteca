# Plan de calidad

**Proyecto:** Sistema de Gestión de Biblioteca (API REST con Java 17 y Spring Boot 3.4.5)
**Repositorio:** https://github.com/david12422/sistema-gestion-biblioteca
**Responsable:** david12422
**Fecha:** 2026-12-16

## 1. Objetivo
Garantizar que la API cumpla los requisitos funcionales del plan de mejoramiento (CRUD de libros y lectores, préstamos, devoluciones y consultas), que aplique los cuatro pilares de la POO y que el código sea legible, probado y mantenible.

## 2. Alcance
Incluye el código fuente de `src/main/java`, las pruebas de `src/test/java`, la colección de Postman y la documentación del repositorio. No incluye una interfaz gráfica ni el despliegue en un servidor de producción. La base de datos es H2 en memoria.

## 3. Estándares

### 3.1 Codificación Java
El estándar se basa en las convenciones de Oracle, con indentación de 4 espacios. Checkstyle lo verifica automáticamente con las reglas de `config/checkstyle/checkstyle.xml`:

| Aspecto | Regla |
|---|---|
| Nombres | Clases en `PascalCase`; métodos, atributos y variables en `camelCase`; constantes en `MAYUSCULAS`. Nombres en español, descriptivos y sin abreviaturas. |
| Importaciones | Explícitas, sin `*`, sin importaciones repetidas ni sin uso. |
| Documentación | Toda clase pública tiene Javadoc que explica su propósito. |
| Formato | Líneas de máximo 120 caracteres, sin tabulaciones, llaves en todos los bloques y un método por bloque de varias líneas. |
| Encapsulamiento | Atributos privados con acceso mediante métodos. |
| Tamaño | Métodos de máximo 40 líneas y máximo 5 parámetros. |

### 3.2 Arquitectura por capas
`controller` → `service` → `repository` → `model`. Los controladores no contienen lógica de negocio. Los servicios reciben sus dependencias por constructor y lanzan excepciones personalizadas, que `GlobalExceptionHandler` traduce a códigos HTTP.

### 3.3 Control de versiones
- **Ramas:** `main` contiene siempre una versión que compila y pasa todas las pruebas. Cada cambio nuevo se desarrolla en una rama `feature/<descripcion>` (o `fix/<descripcion>` para correcciones) y se integra a `main` cuando pasa `mvn test`.
- **Formato de commits:** [Conventional Commits](https://www.conventionalcommits.org/es/), con el mensaje en español:

| Tipo | Uso | Ejemplo |
|---|---|---|
| `feat` | Funcionalidad nueva | `feat: consultar libros disponibles` |
| `fix` | Corrección de un defecto | `fix: devolver 409 en ISBN duplicado` |
| `test` | Pruebas | `test: agregar pruebas de PrestamoService` |
| `refactor` | Cambio interno sin alterar el comportamiento | `refactor(model): renombrar método` |
| `style` | Formato del código | `style: corregir alertas de Checkstyle` |
| `build` / `chore` | Configuración y dependencias | `build: agregar Checkstyle` |
| `docs` | Documentación | `docs: actualizar README` |

## 4. Herramientas

| Herramienta | Uso |
|---|---|
| JUnit 5 + AssertJ | Pruebas unitarias |
| Mockito | Simulación de repositorios en las pruebas de servicios |
| MockMvc | Pruebas de la capa web (códigos HTTP y validaciones) |
| JaCoCo | Medición de cobertura (`target/site/jacoco/index.html`) |
| Checkstyle | Análisis estático del estándar de codificación |
| Postman | Pruebas funcionales de la API (`postman/`) |
| Swagger UI (springdoc) | Documentación interactiva en `/swagger-ui.html` |
| Git + GitHub | Control de versiones |

## 5. Criterios de aceptación
Una versión se acepta cuando cumple **todos** estos criterios:

| N.º | Criterio | Meta | Cómo se verifica |
|---|---|---|---|
| CA-01 | Pruebas unitarias aprobadas | 100 % | `mvn test` |
| CA-02 | Cobertura de líneas de la capa de servicios | ≥ 70 % | Reporte de JaCoCo |
| CA-03 | Casos funcionales de Postman aprobados | 100 % | Collection Runner |
| CA-04 | Alertas de Checkstyle | 0 | `mvn checkstyle:check` |
| CA-05 | Códigos HTTP correctos | 200, 201, 204, 400, 404 y 409 según el caso; nunca 500 ante un error previsible | Casos negativos de Postman |
| CA-06 | Requisitos con al menos un caso de prueba | 100 % | Matriz de trazabilidad |
| CA-07 | Cumplimiento de los checklists de revisión | ≥ 85 % | Checklists |

## 6. Actividades de aseguramiento

| Actividad | Momento | Evidencia |
|---|---|---|
| Revisión del diseño | Antes de implementar el modelo | Checklist de diseño (`03-checklists-de-revision.md`) |
| Revisión de código | Al terminar cada capa | Checklist de código y reporte de Checkstyle |
| Pruebas unitarias | En cada cambio (`mvn test`) | Reporte de JUnit y JaCoCo |
| Pruebas funcionales y negativas | Al terminar el CRUD y las validaciones | `04-casos-de-prueba.md` y la colección de Postman |
| Registro de defectos | Cuando una prueba falla | Tabla de defectos del informe final |
| Informe final | Antes de la sustentación | `05-informe-final-de-calidad.md` |

## 7. Gestión de defectos
Cada defecto se registra con un identificador (`D-nn`), su descripción, la severidad (alta, media o baja), cómo se detectó y el commit que lo corrige. Un defecto se cierra cuando la prueba que lo detectó pasa y existe una prueba automatizada que evita que vuelva a aparecer.

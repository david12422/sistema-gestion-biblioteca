# Sistema de Gestión de Biblioteca

API REST desarrollada con Java 17 y Spring Boot 3.4.5. Permite administrar libros, lectores, administradores y préstamos.

## Requisitos
- JDK 17 o superior.
- Maven 3.6+ (o usar el soporte Maven de VS Code/IntelliJ).
- Conexión a internet la primera vez para descargar dependencias.

## Ejecutar
Desde la carpeta del proyecto:

```bash
mvn spring-boot:run
```

También puedes importar el proyecto como **Existing Maven Project** en IntelliJ o abrir la carpeta en Visual Studio Code con las extensiones de Java.

La aplicación inicia en `http://localhost:8080`.

## Documentación y base de datos
- Swagger UI: http://localhost:8080/swagger-ui.html
- Consola H2: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:biblioteca`
- Usuario: `sa`
- Contraseña: (vacía)

La base H2 es en memoria: los datos se reinician al detener la aplicación.

### Datos de ejemplo
Al arrancar, `src/main/resources/data.sql` carga datos de ejemplo para poder probar la API de inmediato:

| Tabla | Datos | IDs |
|---|---|---|
| Libros | 7 libros; *Rayuela* y *Ficciones* están prestados | 1 a 7 |
| Lectores | Carlos Pérez, María Rodríguez, Andrés Martínez y Sofía Ramírez | 1 a 4 |
| Administradores | Ana Gómez (Coordinadora) y Luis Herrera (Auxiliar de biblioteca) | 5 y 6 |
| Préstamos | 2 activos y 2 devueltos | 1 a 4 |

Lectores y administradores comparten la numeración porque ambos heredan de `Persona`. Los registros nuevos continúan después de los datos de ejemplo: el siguiente libro recibe el id 8, la siguiente persona el 7 y el siguiente préstamo el 5. El script solo se ejecuta con bases embebidas (H2), nunca contra una base externa.

## Documentación de calidad (SQA)
| Documento | Contenido |
|---|---|
| [Diagrama de clases](docs/diseno/diagrama-clases.png) | Modelo final ([SVG](docs/diseno/diagrama-clases.svg), [fuente PlantUML](docs/diseno/diagrama-clases.puml)) |
| [Diagrama UML inicial](docs/diseno/diagrama-uml.pdf) | Diagrama de clases del diseño inicial |
| [Ejercicios POO](ejercicios-poo/) | Tres ejercicios de encapsulamiento, herencia y polimorfismo |
| [Plan de calidad](docs/01-plan-de-calidad.md) | Estándares, herramientas, estrategia de ramas, formato de commits y criterios de aceptación |
| [Matriz de trazabilidad](docs/02-matriz-de-trazabilidad.md) | Requisito → código → pruebas |
| [Checklists de revisión](docs/03-checklists-de-revision.md) | Diseño (UML, SOLID) y código |
| [Casos de prueba](docs/04-casos-de-prueba.md) | 41 casos funcionales con resultado esperado y obtenido |
| [Informe final de calidad](docs/05-informe-final-de-calidad.md) | Métricas, defectos, análisis estático y conclusiones |

## Endpoints

### Libros
| Método | Ruta | Acción |
|---|---|---|
| POST | `/api/libros` | Crear libro |
| GET | `/api/libros` | Listar libros |
| GET | `/api/libros/disponibles` | Listar solo libros disponibles |
| GET | `/api/libros/{id}` | Consultar libro |
| PUT | `/api/libros/{id}` | Actualizar libro |
| DELETE | `/api/libros/{id}` | Eliminar libro |

Ejemplo POST:
```json
{
  "titulo": "Cien años de soledad",
  "autor": "Gabriel García Márquez",
  "categoria": "Novela",
  "isbn": "9780307474728"
}
```

### Lectores
| Método | Ruta | Acción |
|---|---|---|
| POST | `/api/lectores` | Registrar lector |
| GET | `/api/lectores` | Listar lectores |
| GET | `/api/lectores/{id}` | Consultar lector |
| PUT | `/api/lectores/{id}` | Actualizar lector |
| DELETE | `/api/lectores/{id}` | Eliminar lector |

Ejemplo POST:
```json
{
  "nombre": "Laura Gómez",
  "correo": "laura@example.com",
  "documento": "1020304050"
}
```

### Administradores
| Método | Ruta | Acción |
|---|---|---|
| POST | `/api/administradores` | Registrar administrador |
| GET | `/api/administradores` | Listar administradores |
| GET | `/api/administradores/{id}` | Consultar administrador |
| PUT | `/api/administradores/{id}` | Actualizar administrador |
| DELETE | `/api/administradores/{id}` | Eliminar administrador |

Ejemplo POST:
```json
{
  "nombre": "Ana Gómez",
  "correo": "ana@example.com",
  "cargo": "Coordinadora"
}
```

### Préstamos
| Método | Ruta | Acción |
|---|---|---|
| POST | `/api/prestamos?libroId=1&lectorId=1` | Crear préstamo |
| GET | `/api/prestamos` | Listar préstamos |
| GET | `/api/prestamos/activos` | Listar préstamos no devueltos |
| GET | `/api/prestamos/lector/{lectorId}` | Listar préstamos de un lector |
| GET | `/api/prestamos/{id}` | Consultar préstamo |
| PUT | `/api/prestamos/{id}/devolver` | Registrar devolución |

Un libro no puede tener dos préstamos activos simultáneamente. Al registrar la devolución vuelve a estar disponible.

## Ejemplo de flujo
1. Crear un libro con `POST /api/libros` (recibe el id 8).
2. Crear un lector con `POST /api/lectores` (recibe el id 7).
3. Crear un préstamo con `POST /api/prestamos?libroId=8&lectorId=7` (recibe el id 5).
4. Devolverlo con `PUT /api/prestamos/5/devolver`.

## Pilares POO
![Diagrama de clases](docs/diseno/diagrama-clases.png)

- **Abstracción:** `Persona` es una clase abstracta.
- **Encapsulamiento:** atributos privados y acceso mediante métodos.
- **Herencia:** `Lector` y `Administrador` heredan de `Persona`.
- **Polimorfismo:** `Lector` y `Administrador` sobrescriben `mostrarInformacion()`.

## Pruebas

### Unitarias (JUnit 5 + Mockito) y cobertura (JaCoCo)
```bash
mvn test
```
- `service/*ServiceTest`: reglas de negocio con repositorios simulados (Mockito).
- `controller/*ControllerTest`: códigos HTTP, validaciones y manejo de errores con MockMvc en los tres controladores.
- `model/PolimorfismoTest`: comportamiento polimórfico de `Persona`.
- Reporte de cobertura: `target/site/jacoco/index.html` (99,2 % de líneas en el proyecto; 100 % en servicios, controladores y excepciones).

### Funcionales (Postman)
Importar `postman/Biblioteca.postman_collection.json` en Postman y ejecutarla con el **Collection Runner** con la aplicación corriendo. Incluye 41 casos (CP-01 a CP-41), entre positivos, negativos y de valor límite, cada uno con aserciones automáticas.

## Análisis estático (Checkstyle)
Las reglas del estándar de codificación están en `config/checkstyle/checkstyle.xml`: nombres, importaciones sin `*`, Javadoc en clases públicas, llaves, espacios, encapsulamiento y longitud de métodos. Checkstyle se ejecuta automáticamente en cada `mvn test` y detiene la compilación si encuentra alertas. Para ejecutarlo solo:
```bash
mvn checkstyle:check
```

| Medición | Alertas |
|---|---|
| Antes de las correcciones | 71 (44 LeftCurly, 17 MissingJavadocType, 10 AvoidStarImport) |
| Después de las correcciones | 0 |

Los reportes están en `docs/evidencias/`.

## Códigos de error
| Código | Cuándo |
|---|---|
| 400 | Datos inválidos, JSON mal formado, ID no numérico o parámetro faltante |
| 404 | Recurso o ruta inexistente |
| 409 | ISBN/correo/documento duplicado, libro no disponible, devolución repetida o eliminación con préstamos asociados |
| 500 | Error inesperado |

## Estructura
- `controller`: endpoints HTTP.
- `service`: reglas de negocio.
- `repository`: persistencia JPA.
- `model`: entidades.
- `dto`: objetos de entrada.
- `exception`: manejo centralizado de errores.

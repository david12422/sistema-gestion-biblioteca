-- Datos de ejemplo que se cargan en cada arranque (la base H2 es en memoria).
-- Los correos, documentos e ISBN no repiten los ejemplos del README ni de Postman,
-- para que esos ejemplos se puedan ejecutar sin conflictos.

-- Libros (ISBN ficticios con prefijo EJ-)
INSERT INTO libros (id, titulo, autor, categoria, isbn, disponible) VALUES
    (1, 'Cien años de soledad', 'Gabriel García Márquez', 'Novela', 'EJ-0000', TRUE),
    (2, 'Rayuela', 'Julio Cortázar', 'Novela', 'EJ-0001', FALSE),
    (3, 'El túnel', 'Ernesto Sabato', 'Novela', 'EJ-0002', TRUE),
    (4, 'Ficciones', 'Jorge Luis Borges', 'Cuento', 'EJ-0003', FALSE),
    (5, 'Pedro Páramo', 'Juan Rulfo', 'Novela', 'EJ-0004', TRUE),
    (6, 'Breve historia del tiempo', 'Stephen Hawking', 'Ciencia', 'EJ-0005', TRUE),
    (7, 'El principito', 'Antoine de Saint-Exupéry', 'Infantil', 'EJ-0006', TRUE);

-- Personas: herencia JOINED, cada lector y administrador tiene una fila en personas con el mismo id
INSERT INTO personas (id, nombre) VALUES
    (1, 'Carlos Pérez'),
    (2, 'María Rodríguez'),
    (3, 'Andrés Martínez'),
    (4, 'Sofía Ramírez'),
    (5, 'Ana Gómez'),
    (6, 'Luis Herrera');

INSERT INTO lectores (id, correo, documento) VALUES
    (1, 'carlos.perez@example.com', '10203040'),
    (2, 'maria.rodriguez@example.com', '20304050'),
    (3, 'andres.martinez@example.com', '30405060'),
    (4, 'sofia.ramirez@example.com', '40506070');

INSERT INTO administradores (id, correo, cargo) VALUES
    (5, 'ana.gomez@example.com', 'Coordinadora'),
    (6, 'luis.herrera@example.com', 'Auxiliar de biblioteca');

-- Préstamos: dos activos (sus libros quedan no disponibles) y dos devueltos
INSERT INTO prestamos (id, libro_id, lector_id, fecha_prestamo, fecha_devolucion, devuelto) VALUES
    (1, 2, 1, DATEADD('DAY', -3, CURRENT_DATE), NULL, FALSE),
    (2, 4, 2, DATEADD('DAY', -1, CURRENT_DATE), NULL, FALSE),
    (3, 7, 3, DATEADD('DAY', -15, CURRENT_DATE), DATEADD('DAY', -8, CURRENT_DATE), TRUE),
    (4, 1, 4, DATEADD('DAY', -30, CURRENT_DATE), DATEADD('DAY', -20, CURRENT_DATE), TRUE);

-- Los registros nuevos continúan después de los datos de ejemplo
ALTER TABLE libros ALTER COLUMN id RESTART WITH 8;
ALTER TABLE personas ALTER COLUMN id RESTART WITH 7;
ALTER TABLE prestamos ALTER COLUMN id RESTART WITH 5;

INSERT IGNORE INTO categories (name, description) VALUES ('Trabajo', 'Proyectos laborales y entregables');
INSERT IGNORE INTO categories (name, description) VALUES ('Personal', 'Tareas del hogar y vida personal');
INSERT IGNORE INTO categories (name, description) VALUES ('Estudio', 'Cursos, lecturas y prácticas');

INSERT INTO tasks (title, description, completed, created_at)
SELECT 'Configurar Spring Boot', 'Inicializar Estructura de TaskFlow API', false, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM tasks WHERE title = 'Configurar Spring Boot');
INSERT INTO tasks (title, description, completed, created_at)
SELECT 'Estudiar IoC y Beans', 'Comprender Inyección de Dependencias', false, CURRENT_TIMESTAMP
WHERE NOT EXISTS (SELECT 1 FROM tasks WHERE title = 'Estudiar IoC y Beans');

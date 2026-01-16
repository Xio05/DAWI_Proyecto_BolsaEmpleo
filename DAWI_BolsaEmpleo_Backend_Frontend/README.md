COMO EJECUTAR

1.EN MYSQL EJECUTAR:
DROP DATABASE IF EXISTS DAWI_BolsaEmpleo;
CREATE DATABASE DAWI_BolsaEmpleo;

2.ABRIR EL PROYECTO EN SPRING Y EJECUTARLO

3.EN MYSQL:
INSERT INTO CATEGORIA_HABILIDAD (nombre, descripcion) VALUES 
('Desarrollo de Software', 'Lenguajes de programación y frameworks'),
('Idiomas', 'Lenguas extranjeras'),
('Habilidades Blandas', 'Competencias interpersonales');

INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Java', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Spring Boot', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('SQL', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Python', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Inglés', 2);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Liderazgo', 3);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Comunicación', 3);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('COBOL', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Fortran', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('Assembler', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('C', 1);
INSERT INTO HABILIDAD (nombre, categoriaID) VALUES ('C++', 1);

INSERT INTO CURSO (nombre, proveedor, duracionHoras, descripcion, habilidades, precio) VALUES 
('Java Básico', 'Udemy', 40, 'Aprende los fundamentos de Java desde cero', 'POO,Java SE,Lógica', 89.99),
('SQL Profesional', 'Coursera', 30, 'Domina las consultas SQL y bases de datos', 'MySQL,Consultas,BD', 79.99),
('Spring Boot', 'Platzi', 50, 'Desarrollo de aplicaciones web con Spring Boot', 'Spring,APIs REST,Backend', 129.99),
('Python para Data Science', 'edX', 45, 'Análisis de datos y machine learning con Python', 'Python,Pandas,NumPy', 149.99),
('JavaScript Avanzado', 'Udemy', 35, 'Programación avanzada en JavaScript y ES6+', 'JavaScript,ES6,DOM', 69.99),
('React.js Completo', 'Platzi', 60, 'Desarrollo de interfaces modernas con React', 'React,JSX,Hooks', 159.99),
('Docker y Kubernetes', 'Coursera', 40, 'Containerización y orquestación de aplicaciones', 'Docker,Kubernetes,DevOps', 199.99),
('Inglés Técnico IT', 'Cambridge', 80, 'Inglés especializado para profesionales de TI', 'Inglés,Comunicación,IT', 299.99),
('Metodologías Ágiles', 'Scrum.org', 25, 'Scrum, Kanban y gestión ágil de proyectos', 'Scrum,Kanban,Agile', 99.99);



4. REINICIAR PROYECTO EN SPRING Y REGISTRARSE EN LA PAGINA


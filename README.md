# DAWI Proyecto Bolsa de Empleo

Sistema web de bolsa de empleo desarrollado con Spring Boot que conecta candidatos y empresas.

## Características

- **Candidatos**: Registro, perfil, búsqueda de ofertas, postulaciones
- **Empresas**: Publicación de ofertas, gestión de postulantes
- **Sistema de matching**: Recomendaciones basadas en habilidades
- **Capacitaciones**: Cursos disponibles para candidatos

## Tecnologías

- **Backend**: Spring Boot, JPA/Hibernate, MySQL
- **Frontend**: Thymeleaf, Bootstrap, JavaScript
- **Seguridad**: Spring Security

## Instalación

1. Clonar repositorio:
```bash
git clone https://github.com/Xio05/DAWI_Proyecto_BolsaEmpleo..git
```

2. Configurar base de datos MySQL:
```sql
-- Ejecutar script.sql
```

3. Configurar `application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/bolsa_empleo
spring.datasource.username=tu_usuario
spring.datasource.password=tu_password
```

4. Ejecutar aplicación:
```bash
cd DAWI_BolsaEmpleo_Backend_Frontend
./mvnw spring-boot:run
```

## Uso

- **URL**: http://localhost:8080
- **Candidatos**: Registro → Completar perfil → Buscar ofertas
- **Empresas**: Registro → Publicar ofertas → Gestionar postulantes

## Estructura

```
DAWI_BolsaEmpleo_Backend_Frontend/
├── src/main/java/com/cibertec/bolsa/
│   ├── controller/     # Controladores REST y Web
│   ├── entity/         # Entidades JPA
│   ├── service/        # Lógica de negocio
│   ├── repository/     # Repositorios de datos
│   └── dto/           # Objetos de transferencia
├── src/main/resources/
│   ├── templates/      # Vistas Thymeleaf
│   └── static/        # CSS, JS, imágenes
└── script.sql         # Base de datos
```

## Configuración Detallada

### 1. Base de Datos MySQL
```sql
DROP DATABASE IF EXISTS DAWI_BolsaEmpleo;
CREATE DATABASE DAWI_BolsaEmpleo;
```

### 2. Ejecutar proyecto Spring Boot

### 3. Insertar datos iniciales:
```sql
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

INSERT INTO CURSO (nombre, proveedor, duracionHoras, descripcion, habilidades, precio) VALUES 
('Java Básico', 'Udemy', 40, 'Aprende los fundamentos de Java desde cero', 'POO,Java SE,Lógica', 89.99),
('SQL Profesional', 'Coursera', 30, 'Domina las consultas SQL y bases de datos', 'MySQL,Consultas,BD', 79.99),
('Spring Boot', 'Platzi', 50, 'Desarrollo de aplicaciones web con Spring Boot', 'Spring,APIs REST,Backend', 129.99);
```

### 4. Reiniciar proyecto y registrarse en la página

# Level-Up Gamer — Backend (EP3 · DSY1104)

API REST desarrollada con Spring Boot para la tienda e-commerce **Level-Up Gamer**, con persistencia en MariaDB, documentación interactiva en Swagger y seguridad basada en JWT y roles (`ADMIN` y `CLIENTE`).

## Autor
- **Estudiante:** [Andrés Savaria]
- **Asignatura:** DSY1104 — Desarrollo Fullstack II (Sección 001D)

## Stack Tecnológico
- Java + Spring Boot
- Spring Web (API REST)
- Spring Data JPA + MariaDB (`levelupgamer_db`)
- Spring Security + JWT + BCrypt
- Springdoc OpenAPI / Swagger UI
- JUnit 5 + Mockito (`mvn test`)

## Requisitos Previos
- Java JDK 17 o superior
- Maven 3.8+
- MariaDB en ejecución local con la base de datos `levelupgamer_db`

## Configuración y Ejecución
1. Clonar el repositorio:
   ```bash
   git clone [https://github.com/andriufkr/level-up-gamer-backend-EP3.git](https://github.com/andriufkr/level-up-gamer-backend-EP3.git)
   cd level-up-gamer-backend-EP3
   ```
2. Verificar la configuración de conexión local a `levelupgamer_db` en `src/main/resources/application.properties`.
3. Levantar el servidor:
   ```bash
   mvn spring-boot:run
   ```
4. Verificar los servicios:
   - **API Base:** `http://localhost:8080`
   - **Swagger UI:** `http://localhost:8080/swagger-ui/index.html`

## Pruebas Unitarias
```bash
mvn test
```

## Repositorio Frontend
- https://github.com/andriufkr/level-up-gamer-frontend-EP3.git
# 🏦 API Bancaria & Gestión de Servicios Financieros (`api-banco-lmz`)

API RESTful desarrollada con **Java 17** y **Spring Boot 3** para la gestión de servicios bancarios, cuentas y operaciones transaccionales, incorporando seguridad *stateless* con **JWT**, persistencia relacional en **PostgreSQL** y documentación interactiva con **Swagger / OpenAPI 3**.

## 🛠️ Stack Tecnológico

- **Lenguaje:** Java 17
- **Framework:** Spring Boot 3.3.4 (`spring-boot-starter-web`, `spring-boot-starter-validation`)
- **Seguridad:** Spring Security + JWT (`io.jsonwebtoken:jjwt` 0.12.6)
- **Persistencia:** Spring Data JPA / Hibernate + PostgreSQL
- **Documentación API:** SpringDoc OpenAPI (`swagger-ui` v2.6.0)
- **Utilidades y Testing:** Lombok, Spring Boot Test, Spring Security Test, Maven

## ⚙️ Ejecución Local

1. Clonar el repositorio:
   ```bash
   git clone https://github.com/alonsolmz/api-banco-lmz.git
   cd api-banco-lmz
   ```
2. Configurar las credenciales de **PostgreSQL** y el secreto **JWT** en `src/main/resources/application.properties` (o variables de entorno).
3. Ejecutar con Maven Wrapper:
   ```bash
   ./mvnw spring-boot:run
   ```
4. Acceder a la documentación Swagger UI en:
   ```
   http://localhost:8080/swagger-ui.html
   ```

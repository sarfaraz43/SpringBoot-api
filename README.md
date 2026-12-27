# Employee Management REST API

A Java 21 / Spring Boot portfolio backend with CRUD APIs, validation, pagination, JWT authentication, role-based authorization, Swagger documentation, Docker packaging, and CI.

## Technology
- Java 21, Spring Boot 4.2.1, Maven
- Spring MVC, Spring Security, JWT (JJWT)
- Spring Data JPA, Hibernate, MySQL 8
- Bean Validation, OpenAPI / Swagger UI
- JUnit 5, Mockito, Docker, GitHub Actions

## Features
- Employee CRUD endpoints with validation and duplicate-email protection
- Pagination, sorting, and department filtering
- Centralized JSON error responses
- JWT registration and login with BCrypt password hashing
- Stateless authentication with USER and ADMIN roles
- Employee endpoints require JWT; /api/v1/admin/** requires ADMIN
- Swagger UI supports Bearer token authorization
- Docker Compose starts the API and MySQL
- GitHub Actions runs Maven clean verify

## Local setup
Requirements: JDK 21, Maven 3.9+, MySQL 8. Create database: `CREATE DATABASE employee_management;`

PowerShell:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/employee_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:JWT_SECRET="your-strong-base64-secret"
mvn clean verify
mvn spring-boot:run
```

Generate a Base64 secret in PowerShell:
```powershell
[Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
```
Do not use the development fallback JWT secret in a deployed environment.

## Docker
```bash
docker compose up --build
```
Set MYSQL_ROOT_PASSWORD and JWT_SECRET in your environment or a local .env file before deployment. MySQL data is persisted in a named volume.

## Authentication
Register with `POST /api/v1/auth/register`:
```json
{"fullName":"Amit Sharma","email":"amit@example.com","password":"ChangeMe123!"}
```
Login with `POST /api/v1/auth/login`:
```json
{"email":"amit@example.com","password":"ChangeMe123!"}
```
Send the returned token as `Authorization: Bearer <token>`. New accounts receive USER role. To grant a trusted account ADMIN access, run this SQL as a database administrator:
```sql
UPDATE app_users SET role = 'ADMIN' WHERE email = 'admin@example.com';
```

## Employee endpoints
Base path: `/api/v1/employees` (JWT required).

| Method | Endpoint | Purpose |
|---|---|---|
| POST | `/api/v1/employees` | Create employee |
| GET | `/api/v1/employees` | List employees |
| GET | `/api/v1/employees/{id}` | Get employee |
| PUT | `/api/v1/employees/{id}` | Update employee |
| DELETE | `/api/v1/employees/{id}` | Delete employee |

List parameters: page (default 0), size (default 10), sort (example `fullName,asc`), and optional department.
Admin-only example: `GET /api/v1/admin/status`.

## API documentation
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
Use Swagger Authorize and enter the JWT token.

## Configuration
| Variable | Purpose |
|---|---|
| DB_URL | MySQL JDBC URL |
| DB_USERNAME | MySQL username |
| DB_PASSWORD | MySQL password |
| JWT_SECRET | Base64 secret from at least 32 random bytes |
| JWT_EXPIRATION_MS | Token lifetime; default one hour |
| SERVER_PORT | API port; default 8080 |
| MYSQL_ROOT_PASSWORD | Docker MySQL root password |

## Production hardening
- Replace Hibernate ddl-auto=update with Flyway or Liquibase migrations.
- Use a secrets manager and a strong unique JWT secret.
- Configure HTTPS, CORS allow-lists, rate limiting, monitoring, and backups.
- Add token revocation or refresh-token support if immediate logout or long sessions are required.
- Review operational logging and error handling before public deployment.

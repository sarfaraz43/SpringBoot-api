# Employee Management REST API

A Java backend portfolio project demonstrating a clean Spring Boot REST API with MySQL persistence.

## Technology stack

- Java 21
- Spring Boot 4.2.1
- Spring MVC
- Spring Data JPA and Hibernate
- MySQL
- Bean Validation
- Maven
- JUnit 5 and Mockito

## Features

- Create, read, update, and delete employees
- Unique email validation
- Request validation for required fields, email format, and non-negative salary
- Pagination and sorting
- Filter employees by department
- Centralized exception handling with consistent JSON error responses
- Service/repository separation

## Project structure

```text
src/main/java/com/sarfaraz/springbootapi
├── SpringBootApiApplication.java
├── common
│   └── ApiError.java
└── employee
    ├── Employee.java
    ├── EmployeeController.java
    ├── EmployeeRepository.java
    ├── EmployeeRequest.java
    ├── EmployeeResponse.java
    ├── EmployeeService.java
    └── EmployeeServiceImpl.java
└── exception
    ├── DuplicateEmployeeException.java
    ├── EmployeeNotFoundException.java
    └── GlobalExceptionHandler.java
```

## Prerequisites

- JDK 21 or later
- Maven 3.6.3 or later
- MySQL 8 or later

## Database setup

Create the database:

```sql
CREATE DATABASE employee_management;
```

Set the database environment variables before running the application.

**Windows PowerShell:**

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/employee_management"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

**macOS/Linux:**

```bash
export DB_URL="jdbc:mysql://localhost:3306/employee_management"
export DB_USERNAME="root"
export DB_PASSWORD="your_mysql_password"
```

## Run the application

```bash
mvn clean test
mvn spring-boot:run
```

The API runs at `http://localhost:8080`.

## API endpoints

Base path: `/api/v1/employees`

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/employees` | Create an employee |
| GET | `/api/v1/employees` | Get employees with pagination |
| GET | `/api/v1/employees/{id}` | Get employee by ID |
| PUT | `/api/v1/employees/{id}` | Update an employee |
| DELETE | `/api/v1/employees/{id}` | Delete an employee |

Optional query parameters for the list endpoint:

- `page`: zero-based page number (default: 0)
- `size`: page size (default: 10)
- `sort`: property and direction, for example `fullName,asc`
- `department`: filter by department

Example:

```http
GET /api/v1/employees?department=Engineering&page=0&size=10&sort=fullName,asc
```

## Example request

```http
POST /api/v1/employees
Content-Type: application/json
```

```json
{
  "fullName": "Amit Sharma",
  "email": "amit@example.com",
  "department": "Engineering",
  "salary": 65000.00
}
```

## Example update request

```http
PUT /api/v1/employees/1
Content-Type: application/json
```

```json
{
  "fullName": "Amit Sharma",
  "email": "amit.sharma@example.com",
  "department": "Platform",
  "salary": 72000.00
}
```

## Notes

- Hibernate is configured with `ddl-auto=update` for local development. Use reviewed database migrations for production.
- This starter does not yet include authentication or authorization. Do not expose it publicly as a production service until security is added.
- Do not commit real credentials. Configure database values through environment variables.

## Roadmap

- Add Spring Security and JWT authentication
- Add OpenAPI/Swagger documentation
- Add integration tests with a test database
- Add Docker-based application packaging and CI

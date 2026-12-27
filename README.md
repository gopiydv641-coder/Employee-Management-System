# Employee Management System

A RESTful backend application for managing employees and departments. Built with Java 21, Spring Boot, Spring Data JPA, Hibernate, MySQL, and Maven.

## Features

- Employee CRUD (create, read, update, delete)
- Department CRUD
- Employee-to-department many-to-one relationship
- Employee search by first name, last name, or email
- Filter employees by department
- Pagination and sorting
- Request validation and centralized API error responses
- Duplicate email and department-name checks
- Prevent deletion of departments that still contain employees

## Technology

- Java 21
- Spring Boot 3.5.0
- Spring Web
- Spring Data JPA / Hibernate
- MySQL 8.4
- Maven
- JUnit 5 / Spring Boot Test

## Prerequisites

- JDK 21
- Maven 3.9+
- MySQL 8.x installed and running locally
- Postman, Insomnia, or `curl` for API testing

Check your installations:

```bash
java -version
mvn -version
mysql --version
```

## Run with local MySQL

1. Create the database:

```sql
CREATE DATABASE employee_management_db;
```

2. Configure environment variables (or edit `src/main/resources/application.properties`):

PowerShell:

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/employee_management_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

macOS/Linux:

```bash
export DB_URL='jdbc:mysql://localhost:3306/employee_management_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true'
export DB_USERNAME='root'
export DB_PASSWORD='your_mysql_password'
```

3. Start the application:

```bash
mvn spring-boot:run
```

The API is available at `http://localhost:8080`.

## API Reference

All request and response bodies use JSON.

### Departments

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/departments` | Create department |
| GET | `/api/departments` | List departments |
| GET | `/api/departments/{id}` | Get department |
| PUT | `/api/departments/{id}` | Update department |
| DELETE | `/api/departments/{id}` | Delete department if it has no employees |

Create department request:

```json
{
  "name": "Engineering",
  "description": "Software development and infrastructure"
}
```

### Employees

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/employees` | Create employee |
| GET | `/api/employees` | List employees (paginated) |
| GET | `/api/employees/{id}` | Get employee |
| PUT | `/api/employees/{id}` | Update employee |
| DELETE | `/api/employees/{id}` | Delete employee |

Create or update employee request:

```json
{
  "firstName": "Aarav",
  "lastName": "Sharma",
  "email": "aarav.sharma@example.com",
  "phone": "9876543210",
  "salary": 65000.00,
  "joiningDate": "2025-06-16",
  "departmentId": 1
}
```

List employees supports these query parameters:

| Parameter | Default | Meaning |
|---|---|---|
| `search` | none | Matches first name, last name, or email |
| `departmentId` | none | Filters by department ID |
| `page` | `0` | Zero-based page index |
| `size` | `10` | Page size (1–100) |
| `sortBy` | `id` | `id`, `firstName`, `lastName`, `email`, `salary`, `joiningDate` |
| `direction` | `asc` | `asc` or `desc` |

Examples:

```text
GET /api/employees?page=0&size=10
GET /api/employees?search=aarav
GET /api/employees?departmentId=1
GET /api/employees?sortBy=salary&direction=desc
GET /api/employees?search=sharma&departmentId=1&page=0&size=5
```

## Suggested API testing sequence

1. `POST /api/departments` to create Engineering.
2. `POST /api/departments` to create Human Resources.
3. `POST /api/employees` using the ID of an existing department.
4. `GET /api/employees` to verify the employee.
5. `GET /api/employees?search=aarav` to test search.
6. `PUT /api/employees/{id}` to update an employee.
7. `DELETE /api/employees/{id}` to delete the employee.
8. Delete the department after all its employees have been removed or reassigned.

## Error response format

Validation errors return HTTP `400`, missing resources return `404`, and duplicate/conflicting data returns `409`.

Example:

```json
{
  "timestamp": "2026-01-01T10:00:00Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/employees",
  "validationErrors": {
    "email": "Email must be valid"
  }
}
```

## Run tests

```bash
mvn test
```

## Project structure

```text
employee-management-system/
├── src/
│   ├── main/
│   │   ├── java/com/example/ems/
│   │   │   ├── controller/       # REST endpoints
│   │   │   ├── dto/              # API request/response models
│   │   │   ├── entity/           # JPA entities
│   │   │   ├── exception/        # API exceptions and handler
│   │   │   ├── repository/       # Spring Data repositories
│   │   │   ├── service/          # Business logic
│   │   │   └── EmployeeManagementApplication.java
│   │   └── resources/application.properties
│   └── test/java/com/example/ems/
├── .gitignore
├── pom.xml
└── README.md
```

## Design notes and next improvements

This repository is a learning-oriented backend baseline. Hibernate `ddl-auto=update` is convenient locally; use Flyway or Liquibase migrations and `ddl-auto=validate` for a production deployment. Do not commit real credentials. Before exposing the API publicly, add Spring Security, authentication/authorization, rate limiting, HTTPS, production configuration, and integration tests against a disposable database. Consider optimistic locking (`@Version`) if concurrent updates become a requirement.

## License

Add a license file if you intend to distribute or reuse this project publicly.

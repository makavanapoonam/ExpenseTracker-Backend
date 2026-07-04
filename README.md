# Expense Tracker Backend

Java Spring Boot backend for an Expense Tracker application.

## Features

- CRUD APIs for users, expenses, categories, and budgets
- Spring Data JPA persistence with H2 in-memory database
- Validation on API input DTOs
- Swagger/OpenAPI documentation via Springdoc
- Global exception handling

## Requirements

- Java 17 or newer
- Maven 3.8 or newer

## Build and run

```bash
mvn clean package -DskipTests
mvn spring-boot:run
```

Or:

```bash
java -jar target/expensetracker-0.0.1-SNAPSHOT.jar
```

## API documentation

Swagger UI is available at:

- http://localhost:8080/swagger-ui/index.html

## H2 database console

The H2 web console is available at:

- http://localhost:8080/h2-console

Use the following settings:

- JDBC URL: `jdbc:h2:mem:expensetracker`
- User: `sa`
- Password: (leave blank)

## Example API endpoints

- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`
- `POST /api/categories`
- `GET /api/categories`
- `GET /api/categories/{id}`
- `PUT /api/categories/{id}`
- `DELETE /api/categories/{id}`
- `POST /api/budgets`
- `GET /api/budgets`
- `GET /api/budgets/{id}`
- `PUT /api/budgets/{id}`
- `DELETE /api/budgets/{id}`
- `POST /api/expenses`
- `GET /api/expenses`
- `GET /api/expenses/{id}`
- `PUT /api/expenses/{id}`
- `DELETE /api/expenses/{id}`
- `GET /api/expenses/user/{userId}`
- `GET /api/expenses/summary/monthly?userId={userId}&month=2026-07`

## Notes

- H2 is configured for development only. Replace datasource settings in `src/main/resources/application.yml` for production.
- `OpenApiConfig` provides API metadata for Swagger.

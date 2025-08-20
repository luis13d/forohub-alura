# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Development Commands

### Building and Running
- `mvn spring-boot:run` - Run the application in development mode
- `mvn clean compile` - Compile the project
- `mvn clean package` - Build JAR file
- `mvn test` - Run all tests
- `mvn test -Dtest=ClassName` - Run specific test class

### Database Management
- `mvn flyway:migrate` - Run database migrations (configured for dev environment on port 5433)
- `docker compose --profile dev up -d` - Start development PostgreSQL database
- `docker compose --profile prod up -d` - Start production PostgreSQL database  
- `docker compose --profile test up -d` - Start test PostgreSQL database

### Docker Environment
- Development: PostgreSQL on port 5433
- Production: PostgreSQL on port 5434
- Test: PostgreSQL on port 5435

## Architecture Overview

ForoHub is a Spring Boot forum platform with a modular, domain-driven architecture:

### Core Domain Modules
- **authentication**: JWT-based authentication with login/logout endpoints
- **user**: User management with role-based access control (USER/ADMIN roles)
- **topic**: Forum topics with CRUD operations and status management (OPEN/CLOSED/SOLVED)
- **comment**: Comment system for topics
- **course**: Course categories for topic classification

### Infrastructure Layer (`infra` package)
- **security**: JWT token service, security filters, BCrypt password encoding
- **config**: Web configuration and CORS settings
- **docs**: Swagger/OpenAPI documentation configuration
- **exceptions**: Global exception handling with custom exceptions
- **responses**: Standardized API response wrappers (ApiResponse, DataResponse)

### Security Model
- Stateless JWT authentication
- Role-based authorization (USER, ADMIN)
- BCrypt password encryption
- Public endpoints: `/login`, `/users/register`, `/topics/public/**`, Swagger docs
- Protected endpoints: All other `/topics/**`, `/comments/**` require authentication
- Admin endpoints: `/admin/**` requires ADMIN role

### Database Schema
- PostgreSQL with Flyway migrations
- Core entities: users, roles, topics, comments, courses
- Many-to-many relationship: users ↔ roles
- Foreign key relationships: topics → users/courses, comments → users/topics

### Key Technologies
- Spring Boot 3.4.1 with Java 21
- Spring Security with JWT (Auth0 java-jwt 4.4.0)
- Spring Data JPA with PostgreSQL
- Flyway for database migrations
- Lombok for boilerplate reduction
- SpringDoc OpenAPI for API documentation

## Development Environment Setup

Requires `.env` file with database credentials:
```
POSTGRES_USER_DEV=root
DB_DEV=dev
PASSWORD_DB_DEV=123456
POSTGRES_USER_PROD=root
DB_PROD=prod
PASSWORD_DB_PROD=123456
POSTGRES_USER_TEST=root
DB_TEST=test
PASSWORD_DB_TEST=123456
API_TOKEN_SECRET=123456789
DATABASE_URL=jdbc:postgresql://localhost:5434/${DB_PROD}
```

## Testing Strategy
- JUnit 5 for unit tests
- Spring Boot Test for integration tests
- Spring Security Test for security testing
- Test-specific database profile available

## API Documentation
- Swagger UI available at `/swagger-ui.html` when running
- OpenAPI docs at `/v3/api-docs`
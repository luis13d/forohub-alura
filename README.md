# ForoHub - Refactored & Optimized

![Version](https://img.shields.io/badge/version-1.0--BETA-blue.svg)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-green.svg)
![Java](https://img.shields.io/badge/Java-21-orange.svg)
![License](https://img.shields.io/badge/license-MIT-yellow.svg)

ForoHub is a modern forum platform built with Spring Boot, featuring a clean architecture, robust security, and comprehensive API documentation. This project demonstrates best practices in enterprise Java development with a focus on maintainability, scalability, and security.

## 🚀 Key Features

### **Authentication & Security**
- JWT-based stateless authentication
- BCrypt password encryption
- Role-based access control (USER/ADMIN)
- Comprehensive security filtering
- Token validation and refresh

### **Forum Functionality**
- Create, read, update, and delete topics
- Comment system with moderation
- Course categorization (Backend, Frontend, Data Science, etc.)
- User authorization for content management
- Pagination support for large datasets

### **API Excellence**
- RESTful API design
- Comprehensive input validation
- Structured error responses
- Swagger/OpenAPI documentation
- Consistent response format

### **Data Management**
- PostgreSQL production database
- H2 in-memory testing database
- Flyway database migrations
- JPA/Hibernate ORM
- Optimistic locking

## 🏗️ Architecture

ForoHub follows a layered architecture with clear separation of concerns:

```
src/main/java/com/dako/forohub/
├── authentication/          # User authentication logic
│   ├── controller/
│   ├── dto/
│   └── service/
├── comment/                 # Comment management
│   ├── controller/
│   ├── domain/
│   ├── dto/
│   ├── repository/
│   └── service/
├── course/                  # Course categorization
│   ├── domain/
│   └── repository/
├── infra/                   # Infrastructure concerns
│   ├── config/             # Configuration classes
│   ├── docs/               # API documentation
│   ├── exceptions/         # Global exception handling
│   ├── responses/          # Response DTOs
│   └── security/           # Security configuration
├── topic/                   # Topic management
│   ├── controller/
│   ├── domain/
│   ├── dto/
│   ├── repository/
│   └── service/
└── user/                    # User management
    ├── controller/
    ├── domain/
    ├── dto/
    ├── repository/
    └── service/
```

## 🛠️ Technology Stack

### **Core Technologies**
- **Java 21** - Latest LTS version with modern language features
- **Spring Boot 3.4.1** - Enterprise-grade application framework
- **Spring Security 6.4.2** - Comprehensive security framework
- **Spring Data JPA** - Data access abstraction

### **Database & Persistence**
- **PostgreSQL** - Production database
- **H2** - Testing database
- **Flyway** - Database migration management
- **Hibernate** - ORM implementation

### **Development & Build**
- **Maven** - Dependency management and build automation
- **Lombok** - Boilerplate code reduction
- **Spring Boot DevTools** - Development productivity

### **Documentation & Testing**
- **SpringDoc OpenAPI** - API documentation
- **JUnit 5** - Testing framework
- **Spring Boot Test** - Integration testing

### **Security & Authentication**
- **Auth0 java-jwt 4.4.0** - JWT implementation
- **BCrypt** - Password hashing

## 🚀 Quick Start

### Prerequisites
- Java 21 or higher
- Maven 3.8+
- Docker and Docker Compose
- Git

### 1. Clone the Repository
```bash
git clone https://github.com/luis13d/forohub-alura.git
cd forohub-alura
```

### 2. Environment Configuration
Create a `.env` file in the root directory:

```properties
# Development Environment
POSTGRES_USER_DEV=root
DB_DEV=dev
PASSWORD_DB_DEV=123456

# Production Environment
POSTGRES_USER_PROD=root
DB_PROD=prod
PASSWORD_DB_PROD=123456

# Test Environment
POSTGRES_USER_TEST=root
DB_TEST=test
PASSWORD_DB_TEST=123456

# JWT Secret
API_TOKEN_SECRET=your-super-secret-jwt-key-here

# Production Database URL
DATABASE_URL=jdbc:postgresql://localhost:5434/${DB_PROD}
```

### 3. Start Database Services

**For Development:**
```bash
docker compose --profile dev up -d
```

**For Production:**
```bash
docker compose --profile prod up -d
```

**For Testing:**
```bash
docker compose --profile test up -d
```

### 4. Build and Run

**Compile the project:**
```bash
mvn clean compile
```

**Run tests:**
```bash
mvn test
```

**Start the application:**
```bash
mvn spring-boot:run
```

The application will be available at:
- **API:** http://localhost:8080
- **Swagger Documentation:** http://localhost:8080/swagger-ui.html
- **API Docs:** http://localhost:8080/v3/api-docs

## 📚 API Documentation

### **Public Endpoints**
```
GET    /topics/public              - Get all topics (paginated)
GET    /topics/public/{id}         - Get topic by ID
GET    /topics/public/author/{id}  - Get topics by author
```

### **Authentication**
```
POST   /login                      - User login
POST   /users/register             - User registration
```

### **Protected Endpoints (Requires Authentication)**
```
# Topics
GET    /topics/mine                - Get my topics
POST   /topics                     - Create new topic
PATCH  /topics/{id}                - Update topic
DELETE /topics/{id}                - Delete topic

# Comments
GET    /comments/topic/{topicId}   - Get comments for topic
GET    /comments/mine              - Get my comments
POST   /comments/topic/{topicId}   - Create comment
DELETE /comments/{id}              - Delete comment
```

### **Admin Endpoints (Requires ADMIN role)**
```
GET    /admin/**                   - Administrative functions
```

## 🔧 Development

### **Database Migrations**
```bash
# Run Flyway migrations for development
mvn flyway:migrate

# Clean and recreate database
mvn flyway:clean flyway:migrate
```

### **Testing**
```bash
# Run all tests
mvn test

# Run tests with specific profile
mvn test -Dspring.profiles.active=test

# Run specific test class
mvn test -Dtest=TopicServiceTest
```

### **Code Quality**
The project includes comprehensive validation, error handling, and follows Spring Boot best practices:

- Input validation using Bean Validation
- Global exception handling
- Structured logging
- Transaction management
- Security best practices

## 🐳 Docker Deployment

The project includes multi-environment Docker Compose configuration:

```bash
# Development environment
docker compose --profile dev up -d

# Production environment
docker compose --profile prod up -d

# View logs
docker compose logs -f

# Stop services
docker compose down
```

## 🧪 Testing Strategy

- **Unit Tests:** Service layer business logic
- **Integration Tests:** Repository layer database operations
- **Security Tests:** Authentication and authorization
- **H2 In-Memory Database:** Fast, isolated test execution

## 📈 Recent Optimizations

This project has undergone significant refactoring and optimization:

### **Architecture Improvements**
- ✅ Consolidated 4 separate Topic controllers into 1 unified controller
- ✅ Unified 4 Topic services into 1 comprehensive service
- ✅ Enhanced security filters with better error handling
- ✅ Improved global exception handling with structured logging

### **Code Quality Enhancements**
- ✅ Added comprehensive input validation
- ✅ Implemented consistent API response formats
- ✅ Enhanced DTOs with robust validation rules
- ✅ Optimized database queries and transactions

### **Testing & Configuration**
- ✅ Set up H2 in-memory database for testing
- ✅ Configured multi-environment profiles
- ✅ Added comprehensive test coverage
- ✅ Optimized build and deployment process

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add some amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**Luis diaz**


## 🎯 Project Status

This project is actively maintained and represents a complete, production-ready forum platform showcasing modern Java development practices with Spring Boot.

---

*Built with ❤️ using Spring Boot and modern Java development practices*
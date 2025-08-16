# 🏢 HRMS API - Human Resources Management System

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.java.net/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-green.svg)](https://spring.io/projects/spring-boot)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-15-blue.svg)](https://www.postgresql.org/)
[![Docker](https://img.shields.io/badge/Docker-Ready-2496ED.svg)](https://www.docker.com/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)

A comprehensive **Human Resources Management System API** built with modern Java technologies, implementing enterprise-grade patterns and best practices.

## 📋 Table of Contents

- [🎯 Project Overview](#-project-overview)
- [🏗️ Architecture & Design Patterns](#️-architecture--design-patterns)
- [🔐 Security & Authentication](#-security--authentication)
- [🚀 Quick Start](#-quick-start)
- [🐳 Docker Setup](#-docker-setup)
- [📊 API Documentation](#-api-documentation)
- [🔍 API Examples](#-api-examples)
- [🧪 Testing](#-testing)
- [🌍 Environment Variables](#-environment-variables)
- [📁 Project Structure](#-project-structure)
- [🔧 Technical Decisions](#-technical-decisions)

---

## 🎯 Project Overview

**HRMS API** is a RESTful microservice designed to manage organizational resources including departments, employees, projects, and skills. The system supports complex business relationships and provides advanced querying capabilities.

### Core Features

- ✅ **CRUD Operations** for Departments, Employees, Projects, and Skills
- ✅ **Advanced Employee-Project Assignments** with roles, allocation percentages, and date tracking
- ✅ **Soft Delete** functionality for employees and projects
- ✅ **Advanced Filtering** with pagination and sorting
- ✅ **JWT-based Authentication** with role-based authorization
- ✅ **Business Rule Validation** (allocation limits, employee status, date ranges)
- ✅ **Database Migrations** with Flyway
- ✅ **OpenAPI/Swagger Documentation**
- ✅ **Dockerized Deployment**

### Domain Model

```
Departments (1:N) ──────── Employees (N:N) ──────── Skills
                              │    
                              │ (N:N with attributes)
                              │
                           Projects
```

- **Department**: Organizational units with location and contact information
- **Employee**: Staff members with skills, status tracking, and department assignment
- **Project**: Business initiatives with client information and timeline
- **Skill**: Technical competencies categorized by domain
- **EmployeeProject**: Junction entity managing assignments with roles, allocation, and dates

---

## 🏗️ Architecture & Design Patterns

### Clean Architecture (Hexagonal Architecture)

The application follows **Clean Architecture** principles with clear separation of concerns:

```
src/main/java/com/manager/people/hrms/
├── 📁 api/                     # Interface Adapters Layer
│   ├── controller/             # REST Controllers
│   └── exception/              # Global Exception Handling
├── 📁 application/             # Application Layer
│   ├── dto/                    # Data Transfer Objects
│   ├── mapper/                 # DTO-Entity Mappers (MapStruct)
│   └── service/                # Use Cases & Business Logic
├── 📁 domain/                  # Domain Layer (Core Business)
│   ├── model/                  # Entities & Value Objects
│   └── repository/             # Repository Interfaces (Ports)
├── 📁 infrastructure/          # Infrastructure Layer
│   ├── config/                 # Configuration Classes
│   ├── persistence/            # JPA Repository Implementations
│   └── security/               # Authentication & Authorization
└── 📁 shared/                  # Shared Components
    ├── exception/              # Custom Exceptions & Error Messages
    └── validation/             # Custom Validators
```

### Design Patterns Implemented

#### 🎯 **Repository Pattern**
- **Domain Layer**: Defines repository interfaces (`EmployeeRepository`, `ProjectRepository`)
- **Infrastructure Layer**: JPA implementations that extend Spring Data repositories
- **Benefits**: Decouples business logic from data persistence

#### 🏭 **Factory Pattern**
- **`EmployeeProjectFactory`**: Centralizes business rules for creating employee-project assignments
- **Validation**: Ensures allocation percentages, active employee status, and date consistency

#### 🎨 **Strategy Pattern**
- **Assignment Validation Strategies**: Modular validation rules for employee assignments
  - `ActiveEmployeeValidationStrategy`: Ensures only active employees can be assigned
  - `AllocationLimitValidationStrategy`: Prevents over-allocation beyond 100%
  - `ProjectStatusValidationStrategy`: Validates project status for assignments

#### 🗺️ **Mapper Pattern**
- **MapStruct Integration**: Type-safe, compile-time DTO-Entity mapping
- **Custom Mappers**: Handle complex mappings with audit fields and relationships

#### 🔍 **Specification Pattern**
- **JPA Specifications**: Dynamic query building for complex filtering
- **Business Rules**: Encapsulates domain-specific query logic

#### 🛡️ **Chain of Responsibility**
- **Validation Pipeline**: Sequential validation of business rules
- **Error Handling**: Global exception handling with consistent error responses

---

## 🔐 Security & Authentication

### JWT-based Authentication

The API uses **JSON Web Tokens (JWT)** for stateless authentication:

- **Token-based**: No server-side sessions required
- **Role-based Authorization**: Three distinct roles with different permissions
- **Configurable Users**: Demo users defined via environment variables

### Authorization Matrix

| Endpoint Category | ADMIN | MANAGER | VIEWER |
|------------------|-------|---------|--------|
| **Authentication** | ✅ | ✅ | ✅ |
| **Departments** | ✅ CRUD + Delete | ❌ | 👁️ Read Only |
| **Employees** | ✅ CRUD + Soft Delete | ✅ CRUD | 👁️ Read Only |
| **Skills** | ✅ CRUD + Delete | ❌ | 👁️ Read Only |
| **Projects** | ✅ CRUD + Soft Delete | ✅ CRUD | 👁️ Read Only |
| **Assignments** | ✅ Full Management | ✅ Full Management | 👁️ Read Only |

### Demo Users

Configure demo users via the `DEMO_USERS` environment variable:

```bash
# Format: username:password:role,username:password:role
DEMO_USERS=admin:admin123:ADMIN,manager:manager123:MANAGER,viewer:viewer123:VIEWER
```

---

## 🚀 Quick Start

### Prerequisites

- **Java 21** or higher
- **PostgreSQL 15+** (or Docker)
- **Maven 3.8+**

### 1. Clone & Setup

```bash
git clone <repository-url>
cd hrms-api

# Set environment variables
export DB_USERNAME=postgres
export DB_PASSWORD=admin
export DEMO_USERS=admin:admin123:ADMIN,manager:manager123:MANAGER,viewer:viewer123:VIEWER
```

### 2. Database Setup

```bash
# Create database
createdb hrms_db

# Or use Docker PostgreSQL
docker run -d --name postgres-hrms \
  -e POSTGRES_DB=hrms_db \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=admin \
  -p 5432:5432 postgres:15-alpine
```

### 3. Run Application

```bash
# Build and run
./mvnw clean spring-boot:run

# Application starts on http://localhost:8080
```

### 4. API Access

- **Swagger UI**: http://localhost:8080/swagger-ui/index.html
- **Health Check**: http://localhost:8080/actuator/health
- **API Base URL**: http://localhost:8080/api/v1

---

## 🐳 Docker Setup

### Full Dockerized Environment

Use the provided Docker Compose setup for a complete containerized environment:

```bash
# Start all services (PostgreSQL + HRMS API)
docker-compose up --build -d

# View logs
docker-compose logs -f

# Stop services
docker-compose down
```

### Management Scripts

**Windows:**
```cmd
# Start everything
docker-run.bat start

# Show logs
docker-run.bat logs

# Check status
docker-run.bat status

# Clean up
docker-run.bat clean
```

**Linux/Mac:**
```bash
# Make executable and run
chmod +x docker-run.sh
./docker-run.sh start
```

### Docker Features

- ✅ **Multi-stage Dockerfile** for optimized builds
- ✅ **Health checks** for both database and application
- ✅ **Non-root user** for security
- ✅ **JVM optimization** for containers
- ✅ **Persistent volumes** for data
- ✅ **Network isolation** with custom networks

---

## 📊 API Documentation

### Interactive Documentation

Visit **Swagger UI** at: http://localhost:8080/swagger-ui/index.html

### OpenAPI Specification

Access the OpenAPI spec at: http://localhost:8080/v3/api-docs

### Postman Collection

Import the provided Postman collection for comprehensive API testing:

📁 **File**: `postman/HRMS-API.postman_collection.json`

**Features:**
- ✅ **Automated JWT Token Management**
- ✅ **Pre-configured Demo Requests**
- ✅ **Environment Variables**
- ✅ **Test Scripts for Validation**
- ✅ **Complete CRUD Workflows**

**Collection Structure:**
```
🔐 Authentication
├── Login as Admin
├── Login as Manager
└── Login as Viewer

🏢 Departments
├── Get All Departments
├── Create Department
├── Update Department
└── Delete Department

👥 Employees
├── Get Employees (with filters)
├── Create Employee
├── Update Employee
├── Get Employee by ID
└── Soft Delete Employee

🎯 Skills
├── Get All Skills
├── Create Skill
├── Update Skill
└── Delete Skill

📊 Projects
├── Get Projects (with filters)
├── Create Project
├── Update Project
├── Get Project by ID
└── Soft Delete Project

🔗 Assignments
├── Get Project Assignments
├── Assign Employee to Project
└── Remove Assignment
```

---

## 🔍 API Examples

### Authentication

#### Login
```http
POST /api/v1/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

**Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "username": "admin",
  "role": "ADMIN",
  "message": "Authentication successful"
}
```

### Employee Management

#### Get Employees with Filters
```http
GET /api/v1/employees?status=ACTIVE&departmentId=1&skill=Java&page=0&size=10&sort=name,asc
Authorization: Bearer <jwt_token>
```

**Response (200 OK):**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Ana García",
      "email": "ana.garcia@company.com",
      "phone": "+1-555-0101",
      "gender": "F",
      "status": "ACTIVE",
      "hireDate": "2024-01-15",
      "annualSalary": 75000.00,
      "department": {
        "id": 1,
        "name": "Engineering",
        "location": "New York"
      },
      "skills": [
        {
          "id": 1,
          "name": "Java",
          "category": "BACKEND"
        },
        {
          "id": 2,
          "name": "Spring Boot",
          "category": "BACKEND"
        }
      ]
    }
  ],
  "pageable": {
    "pageNumber": 0,
    "pageSize": 10,
    "sort": { "sorted": true }
  },
  "totalElements": 1,
  "totalPages": 1,
  "first": true,
  "last": true
}
```

#### Create Employee
```http
POST /api/v1/employees
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "name": "Carlos Mendoza",
  "email": "carlos.mendoza@company.com",
  "phone": "+1-555-0102",
  "gender": "M",
  "status": "ACTIVE",
  "hireDate": "2024-02-01",
  "annualSalary": 80000.00,
  "departmentId": 1,
  "skillIds": [1, 3, 5]
}
```

**Response (201 Created):**
```json
{
  "id": 5,
  "name": "Carlos Mendoza",
  "email": "carlos.mendoza@company.com",
  "phone": "+1-555-0102",
  "gender": "M",
  "status": "ACTIVE",
  "hireDate": "2024-02-01",
  "annualSalary": 80000.00,
  "department": {
    "id": 1,
    "name": "Engineering",
    "location": "New York"
  },
  "skills": [
    { "id": 1, "name": "Java", "category": "BACKEND" },
    { "id": 3, "name": "React", "category": "FRONTEND" },
    { "id": 5, "name": "Docker", "category": "OPS" }
  ]
}
```

### Project Assignments

#### Assign Employee to Project
```http
POST /api/v1/projects/1/assignments
Authorization: Bearer <jwt_token>
Content-Type: application/json

{
  "employeeId": 2,
  "role": "DEV",
  "allocationPercentage": 75,
  "assignmentDate": "2024-02-15"
}
```

**Response (201 Created):**
```json
{
  "id": 3,
  "employee": {
    "id": 2,
    "name": "María López",
    "email": "maria.lopez@company.com"
  },
  "project": {
    "id": 1,
    "name": "E-commerce Platform",
    "client": "TechCorp Inc."
  },
  "role": "DEV",
  "allocationPercentage": 75,
  "assignmentDate": "2024-02-15"
}
```

### Error Responses

#### Validation Error (400 Bad Request)
```json
{
  "timestamp": "2024-02-20T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/api/v1/employees",
  "details": [
    "Email must be valid",
    "Annual salary must be positive",
    "Name cannot be blank"
  ]
}
```

#### Business Rule Violation (422 Unprocessable Entity)
```json
{
  "timestamp": "2024-02-20T10:30:00",
  "status": 422,
  "error": "Unprocessable Entity",
  "message": "Total allocation percentage for employee exceeds 100% in overlapping date ranges",
  "path": "/api/v1/projects/1/assignments"
}
```

#### Not Found (404)
```json
{
  "timestamp": "2024-02-20T10:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "Employee not found with ID: 999",
  "path": "/api/v1/employees/999"
}
```

#### Forbidden (403)
```json
{
  "timestamp": "2024-02-20T10:30:00",
  "status": 403,
  "error": "Forbidden",
  "message": "Access denied",
  "path": "/api/v1/departments"
}
```

---

## 🧪 Testing

### Unit Tests

The project includes comprehensive unit tests for business logic:

```bash
# Run all tests
./mvnw test

# Run specific test class
./mvnw test -Dtest=EmployeeServiceTest

# Generate coverage report
./mvnw jacoco:report
```

**Test Coverage:**
- ✅ **Service Layer**: Business logic and validation rules
- ✅ **Domain Models**: Entity behavior and constraints
- ✅ **Mappers**: DTO-Entity conversions
- ✅ **Validators**: Custom validation logic
- ✅ **Strategy Patterns**: Assignment validation strategies

### Test Structure

```
src/test/java/
├── application/service/
│   ├── DepartmentServiceTest.java
│   ├── EmployeeServiceTest.java
│   ├── ProjectServiceTest.java
│   ├── ProjectAssignmentServiceTest.java
│   └── SkillServiceTest.java
└── HrmsApiApplicationTests.java
```

### Key Test Scenarios

- **Business Rules**: Allocation limits, employee status validation
- **Edge Cases**: Boundary conditions and error scenarios
- **Data Integrity**: Relationship constraints and soft deletes
- **Security**: Authorization and authentication flows

---

## 🌍 Environment Variables

### Required Variables

```bash
# Database Configuration
DB_USERNAME=postgres
DB_PASSWORD=admin

# JWT Configuration (Optional - has defaults)
JWT_SECRET=your-secret-key-here
JWT_EXPIRATION=86400000

# Demo Users (Optional - has defaults)
DEMO_USERS=admin:admin123:ADMIN,manager:manager123:MANAGER,viewer:viewer123:VIEWER

# Spring Profiles (Optional)
SPRING_PROFILES_ACTIVE=dev
```

### Docker Environment

When using Docker Compose, all variables are pre-configured in the `docker-compose.yml` file. You can override them by creating a `.env` file:

```bash
# .env file (optional)
DB_PASSWORD=my-secure-password
JWT_SECRET=my-super-secret-jwt-key
DEMO_USERS=admin:newpassword:ADMIN,manager:newpass:MANAGER
```

---

## 📁 Project Structure

```
hrms-api/
├── 📁 src/main/java/com/manager/people/hrms/
│   ├── 📁 api/                 # REST API Layer
│   │   ├── controller/         # REST Controllers
│   │   └── exception/          # Global Exception Handling
│   ├── 📁 application/         # Application Layer
│   │   ├── dto/               # Request/Response DTOs
│   │   ├── mapper/            # MapStruct Mappers
│   │   └── service/           # Business Services
│   │       └── assignment/    # Assignment Strategies
│   ├── 📁 domain/             # Domain Layer
│   │   ├── model/            # Entities & Enums
│   │   └── repository/       # Repository Interfaces
│   ├── 📁 infrastructure/     # Infrastructure Layer
│   │   ├── config/           # Configuration Classes
│   │   ├── persistence/      # JPA Implementations
│   │   └── security/         # Security Components
│   ├── 📁 shared/            # Shared Components
│   │   ├── exception/        # Custom Exceptions
│   │   └── validation/       # Custom Validators
│   └── HrmsApiApplication.java
├── 📁 src/main/resources/
│   ├── 📁 db/migration/       # Flyway SQL Scripts
│   ├── application.yml        # Main Configuration
│   ├── application-docker.yml # Docker Configuration
│   └── application-test.yml   # Test Configuration
├── 📁 src/test/java/          # Unit Tests
├── 📁 postman/               # Postman Collection
├── 📄 docker-compose.yml     # Docker Orchestration
├── 📄 Dockerfile            # Application Container
├── 📄 docker-run.bat        # Windows Docker Script
├── 📄 docker-run.sh         # Linux/Mac Docker Script
├── 📄 .dockerignore         # Docker Build Optimization
└── 📄 pom.xml               # Maven Dependencies
```

---

## 🔧 Technical Decisions

### Framework & Technology Choices

| Technology | Version | Rationale |
|------------|---------|-----------|
| **Java** | 21 | Latest LTS with modern language features (records, pattern matching) |
| **Spring Boot** | 3.3.5 | Mature ecosystem, excellent integration, production-ready |
| **PostgreSQL** | 15 | ACID compliance, advanced JSON support, excellent performance |
| **MapStruct** | Latest | Compile-time mapping, type safety, performance |
| **Flyway** | Embedded | Database version control, team collaboration |
| **JWT** | JJWT 0.12.3 | Stateless authentication, scalability |

### Architectural Decisions

#### ✅ **Hexagonal Architecture**
- **Pros**: Clean separation of concerns, testability, maintainability
- **Trade-offs**: Initial complexity, more files to manage
- **Outcome**: Excellent testability and clear business logic isolation

#### ✅ **Strategy Pattern for Validations**
- **Pros**: Extensible validation rules, single responsibility
- **Trade-offs**: More classes for simple validations
- **Outcome**: Easy to add new business rules without modifying existing code

#### ✅ **MapStruct over Manual Mapping**
- **Pros**: Compile-time safety, performance, less boilerplate
- **Trade-offs**: Learning curve, build-time dependency
- **Outcome**: Significant reduction in mapping errors and maintenance

#### ✅ **Soft Delete Implementation**
- **Pros**: Data retention, audit trails, recovery capability
- **Trade-offs**: Query complexity, storage overhead
- **Outcome**: Better data governance and recovery options

#### ✅ **Environment-based Configuration**
- **Pros**: 12-factor app compliance, security, flexibility
- **Trade-offs**: Runtime configuration complexity
- **Outcome**: Secure credential management and environment portability

### Database Design Decisions

#### ✅ **Flyway for Migrations**
- **Pros**: Version control, team synchronization, rollback capability
- **Trade-offs**: Initial setup complexity
- **Outcome**: Reliable database evolution across environments

#### ✅ **JPA Auditing**
- **Pros**: Automatic timestamp and user tracking
- **Trade-offs**: Framework coupling
- **Outcome**: Comprehensive audit trails with minimal code

#### ✅ **Composite Keys for Junction Tables**
- **Pros**: Natural relationship modeling, referential integrity
- **Trade-offs**: Query complexity
- **Outcome**: Clear business relationships and data consistency

### Security Design

#### ✅ **JWT with Role-based Authorization**
- **Pros**: Stateless, scalable, fine-grained permissions
- **Trade-offs**: Token management complexity
- **Outcome**: Secure, scalable authentication system

#### ✅ **Method-level Security**
- **Pros**: Fine-grained control, declarative approach
- **Trade-offs**: Annotation overhead
- **Outcome**: Clear security boundaries and easy maintenance

---

## 🤝 Contributing

1. **Fork** the repository
2. **Create** a feature branch: `git checkout -b feature/amazing-feature`
3. **Commit** changes: `git commit -m 'Add amazing feature'`
4. **Push** to branch: `git push origin feature/amazing-feature`
5. **Open** a Pull Request

### Development Guidelines

- Follow **Clean Code** principles
- Write **comprehensive tests** for new features
- Update **API documentation** for endpoint changes
- Use **conventional commits** for clear history
- Ensure **Docker compatibility** for all changes

---

## 📞 Support

- 📧 **Email**: andrestinoco06@outlook.com

---

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

---

<div align="center">

**🚀 Built with passion for clean, maintainable, and scalable enterprise applications**

---

⭐ **Star this repository if you found it helpful!**

</div>

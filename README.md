# EduPortal — Student Management System

A production-ready student management REST API built with Spring Boot (Spring MVC), Spring Security, JWT authentication, and Hibernate (Spring Data JPA).

## Features
- JWT-based authentication with role-based access control (ADMIN, INSTRUCTOR, STUDENT)
- Student CRUD with duplicate email/roll-number prevention
- Instructor CRUD
- Course management with capacity and instructor assignment
- Enrollment system with duplicate-enrollment prevention and course capacity enforcement
- Grade assignment per enrollment
- Global exception handling with consistent JSON error responses and field-level validation errors
- BCrypt password hashing
- H2 in-memory database for zero-config local runs (MySQL config included, commented out)

## Getting Started

### Prerequisites
- Java 17+
- Maven 3.8+

### Run locally
```bash
mvn spring-boot:run
```
API available at `http://localhost:8081`. H2 console at `http://localhost:8081/h2-console` (JDBC URL: `jdbc:h2:mem:eduportal`).

### Build a jar
```bash
mvn clean package
java -jar target/eduportal-1.0.0.jar
```

## API Overview

| Method | Endpoint                          | Access                        |
|--------|------------------------------------|-------------------------------|
| POST   | /api/auth/register                 | Public                        |
| POST   | /api/auth/login                    | Public                        |
| POST   | /api/students                      | ADMIN, INSTRUCTOR              |
| GET    | /api/students, /{id}               | Authenticated / ADMIN,INSTRUCTOR|
| PUT    | /api/students/{id}                 | ADMIN, INSTRUCTOR              |
| DELETE | /api/students/{id}                 | ADMIN                          |
| POST   | /api/instructors                   | ADMIN                          |
| GET    | /api/instructors, /{id}             | Authenticated                  |
| POST   | /api/courses                       | ADMIN                          |
| GET    | /api/courses, /{id}                 | Authenticated                  |
| PUT    | /api/courses/{id}                  | ADMIN, INSTRUCTOR              |
| POST   | /api/enrollments                   | Authenticated                  |
| GET    | /api/enrollments/student/{id}       | Authenticated                  |
| GET    | /api/enrollments/course/{id}        | ADMIN, INSTRUCTOR              |
| PATCH  | /api/enrollments/{id}/grade         | ADMIN, INSTRUCTOR              |
| DELETE | /api/enrollments/{id}                | ADMIN, INSTRUCTOR              |

All authenticated requests need `Authorization: Bearer <token>` from the login/register response.

## Tech Stack
Spring Boot 3.3 · Spring MVC · Spring Security · Hibernate (Spring Data JPA) · JWT (jjwt) · H2 / MySQL · Lombok · Bean Validation

## Production Notes
- Replace `app.jwt.secret` with a long, randomly generated secret before deploying.
- Switch the datasource block to MySQL for production (see comments in `application.properties`).
- Tighten CORS in `SecurityConfig` to your real frontend domain.

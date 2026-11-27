# Spring Security JWT Authentication

A Spring Boot 3 REST API demonstrating **stateless JWT authentication** using **Spring Security 6**, **MySQL**, and **BCrypt password hashing**.

Users can register, log in to receive a JWT, and access protected endpoints based on their assigned role (`USER` or `ADMIN`).

---

## Features

- User registration
- User login with JWT generation
- Stateless authentication using JWT
- BCrypt password hashing
- MySQL database integration using Spring Data JPA
- Role-based authorization (`USER`, `ADMIN`)
- Custom JWT authentication filter
- Custom `401 Unauthorized` JSON response
- Protected REST endpoints
- Automated integration tests using JUnit, MockMvc, and Spring Security Test

---

## Technologies Used

| Technology | Purpose |
|---|---|
| Java 17+ | Programming language |
| Spring Boot 3 | Application framework |
| Spring Security 6 | Authentication and authorization |
| Spring Data JPA | Database access |
| MySQL | Local relational database |
| JJWT | JWT generation and validation |
| BCrypt | Password hashing |
| Maven | Build and dependency management |
| JUnit 5 | Testing |
| MockMvc | HTTP endpoint testing |
| Spring Security Test | Security-related test utilities |

---

## Project Structure

```text
src/main/java/com/spring/SecurityDemo
├── config
│   ├── DataInitializer.java
│   └── SecurityConfig.java
├── controller
│   ├── AuthController.java
│   └── HelloController.java
├── dto
│   ├── LoginRequest.java
│   ├── LoginResponse.java
│   └── RegisterRequest.java
├── entity
│   └── User.java
├── jwt
│   ├── JwtAuthenticationEntryPoint.java
│   ├── JwtAuthenticationFilter.java
│   └── JwtUtils.java
├── repository
│   └── UserRepository.java
└── service
    └── UserDetailsServiceImpl.java

src/test/java/com/spring/SecurityDemo
└── SecurityJwtApplicationTests.java
```

---

## Database Setup

Create a local MySQL database:

```sql
CREATE DATABASE IF NOT EXISTS security_db;
```

Update the database credentials in:

```text
src/main/resources/application.properties
```

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/security_db
spring.datasource.username=root
spring.datasource.password=your_mysql_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true

app.jwt.secret=change-this-to-a-very-long-random-secret-key-at-least-64-characters
app.jwt.expiration-ms=3600000
```

The `users` table is created or updated automatically by Hibernate.

> **Important:** Do not commit real database credentials or JWT secrets to a public repository. Use environment variables in production.

---

## JWT Configuration

| Property | Description |
|---|---|
| `app.jwt.secret` | Secret key used to sign JWTs |
| `app.jwt.expiration-ms` | JWT expiration time in milliseconds |

The current expiration value is:

```properties
app.jwt.expiration-ms=3600000
```

This means the JWT expires after **1 hour**.

---

## How Authentication Works

### Registration

1. Client sends username, password, and role to `/api/auth/register`.
2. The password is hashed using BCrypt.
3. The user is saved in the MySQL `users` table.

### Login

1. Client sends username and password to `/api/auth/login`.
2. Spring Security loads the user through `UserDetailsServiceImpl`.
3. The submitted password is compared with the stored BCrypt hash.
4. If valid, a JWT is generated and returned.
5. The client stores the JWT and sends it with protected requests.

### Protected Request

1. Client sends the JWT in the `Authorization` header.
2. `JwtAuthenticationFilter` extracts and validates the token.
3. The user is loaded from MySQL.
4. Spring Security stores the authenticated user in the `SecurityContext`.
5. Role-based authorization is applied.
6. The controller executes if authorization succeeds.

---

## API Endpoints

| Method | Endpoint | Access | Description |
|---|---|---|---|
| `POST` | `/api/auth/register` | Public | Register a new user |
| `POST` | `/api/auth/login` | Public | Authenticate user and return JWT |
| `GET` | `/api/hello` | Authenticated | Accessible by any valid JWT user |
| `GET` | `/api/user` | `ROLE_USER` | User-only endpoint |
| `GET` | `/api/admin` | `ROLE_ADMIN` | Admin-only endpoint |

---

## Run the Application

Make sure MySQL is running and the database credentials are correct.

From the project root, run:

```bash
mvn spring-boot:run
```

The application starts at:

```text
http://localhost:8080
```

Spring Boot’s Maven plugin provides the `spring-boot:run` goal to compile and start the application. [98]

---

## API Testing

### Register a user

```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "john",
  "password": "john@123",
  "role": "USER"
}
```

Expected response:

```text
201 Created
User registered successfully
```

### Register an admin

```http
POST http://localhost:8080/api/auth/register
Content-Type: application/json

{
  "username": "admin1",
  "password": "admin@123",
  "role": "ADMIN"
}
```

### Login

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "john",
  "password": "john@123"
}
```

Expected response:

```json
{
  "token": "eyJhbGciOiJIUzM4NCJ9...",
  "type": "Bearer",
  "username": "john",
  "role": "USER"
}
```

Copy the value of `token`.

### Access a protected endpoint

```http
GET http://localhost:8080/api/hello
Authorization: Bearer <your-jwt-token>
```

Expected response:

```text
Hello, authenticated user!
```

### Access user endpoint

```http
GET http://localhost:8080/api/user
Authorization: Bearer <user-jwt-token>
```

Expected response:

```text
Hello, USER!
```

### Access admin endpoint

```http
GET http://localhost:8080/api/admin
Authorization: Bearer <admin-jwt-token>
```

Expected response:

```text
Hello, ADMIN!
```

### Access admin endpoint with user token

```http
GET http://localhost:8080/api/admin
Authorization: Bearer <user-jwt-token>
```

Expected response:

```text
403 Forbidden
```

### Access protected endpoint without token

```http
GET http://localhost:8080/api/hello
```

Expected response:

```text
401 Unauthorized
```

---

## cURL Examples

### Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"john@123","role":"USER"}'
```

### Login

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"john","password":"john@123"}'
```

### Access protected endpoint

```bash
curl http://localhost:8080/api/hello \
  -H "Authorization: Bearer <your-jwt-token>"
```

---

## Run Tests

From the project root, run:

```bash
mvn test
```

Or, if your project includes the Maven Wrapper:

```bash
./mvnw test
```

On Windows PowerShell:

```powershell
.\mvnw.cmd test
```

The tests use `@SpringBootTest` and `@AutoConfigureMockMvc`, which load the application context and simulate HTTP requests without requiring the server to run on port 8080. [123][126]

Expected result:

```text
BUILD SUCCESS
```

---

## Test Cases

| Test | Expected result |
|---|---|
| Register a new user | `201 Created` |
| Register an existing username | `409 Conflict` |
| Login with valid credentials | `200 OK` |
| Login with invalid password | `401 Unauthorized` |
| Access protected endpoint without JWT | `401 Unauthorized` |
| Access protected endpoint with valid JWT | `200 OK` |
| `USER` accesses `/api/user` | `200 OK` |
| `USER` accesses `/api/admin` | `403 Forbidden` |
| `ADMIN` accesses `/api/admin` | `200 OK` |

---

## Security Details

- Passwords are never stored in plain text.
- Passwords are hashed using BCrypt.
- The application does not create HTTP sessions.
- No `JSESSIONID` cookie is required.
- JWTs are validated on every protected request.
- Roles are stored in the database and converted to Spring Security authorities.
- Public endpoints are limited to `/api/auth/**`.
- All other endpoints require authentication.

---

## Initial Users

The application creates the following users automatically if they do not already exist:

| Username | Password | Role |
|---|---|---|
| `user1` | `password1` | `USER` |
| `admin` | `adminpass` | `ADMIN` |

These users are created by `DataInitializer` when the application starts.

---

## Possible Improvements

- Add refresh tokens
- Add JWT logout and token revocation
- Add DTO validation using `@NotBlank`, `@Size`, and `@Email`
- Add a global exception handler
- Add CORS configuration for frontend applications
- Use environment variables for database credentials and JWT secret
- Add HTTPS in production
- Add audit logging for authentication events
- Add pagination and search endpoints for real business data

---

## License

This project is for learning and demonstration purposes.

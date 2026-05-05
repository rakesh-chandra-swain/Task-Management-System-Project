================================================================================
  TEAM TASK MANAGER — Enterprise Full-Stack Application
  Version: 1.0.0  |  Java 17 + Spring Boot 3.2 + React 18 + MySQL 8
================================================================================

  "A production-grade, role-based team collaboration platform built on a
   secure, scalable, and containerized microservice-ready architecture."

================================================================================
TABLE OF CONTENTS
================================================================================
  1.  Executive Summary
  2.  Architecture Overview
  3.  Technology Stack
  4.  Core Features
  5.  Security Model
  6.  Project Structure
  7.  Data Model & Entity Relationships
  8.  REST API Reference
  9.  Authentication Flow
  10. Running with Docker (Production Mode)
  11. Running Locally (Development Mode)
  12. Environment Configuration
  13. Database Setup
  14. Unit Testing
  15. API Documentation (Swagger)
  16. Default Credentials
  17. Deployment Notes
  18. Known Limitations & Future Roadmap
================================================================================

================================================================================
1. EXECUTIVE SUMMARY
================================================================================

Team Task Manager is a production-ready, enterprise-grade full-stack web
application designed to streamline team collaboration, project ownership, and
task lifecycle management across organizations of any size.

The platform enforces strict role-based access control (RBAC) with two distinct
roles — ADMIN and MEMBER — each with clearly defined permissions enforced at
both the API layer (Spring Security @PreAuthorize) and the UI layer (conditional
rendering based on JWT claims).

Key business capabilities:
  - Centralized project and task management across teams
  - Secure JWT-based authentication with token expiry
  - Self-service password recovery via time-limited reset tokens
  - Real-time dashboard analytics (total, completed, pending, overdue tasks)
  - Full REST API with interactive Swagger documentation
  - One-command Docker deployment for any environment

================================================================================
2. ARCHITECTURE OVERVIEW
================================================================================

  [ React 18 SPA ]  <--HTTP/JSON-->  [ Nginx Reverse Proxy ]
                                              |
                                     [ Spring Boot 3.2 ]
                                              |
                              +--------------+---------------+
                              |                              |
                       [ Spring Security ]          [ Spring Data JPA ]
                       [ JWT Auth Filter ]                  |
                       [ @PreAuthorize  ]           [ MySQL 8.0 DB ]

Layered Backend Architecture:
  Controller Layer  →  Service Layer  →  Repository Layer  →  Database

  - Controllers   : Handle HTTP requests, input validation, response mapping
  - Services      : Business logic, DTO mapping, transaction management
  - Repositories  : JPA interfaces with custom JPQL queries
  - Security      : Stateless JWT filter chain, BCrypt password encoding

Frontend Architecture:
  - React Context API for global auth state (JWT token + user info)
  - Axios interceptors for automatic Bearer token injection
  - Protected Routes with role-based redirect guards
  - Nginx serves static build and proxies /api/* to backend container

Container Architecture (Docker Compose):
  taskmanager-mysql    → MySQL 8.0  (internal port 3306, host port 3307)
  taskmanager-backend  → Spring Boot (internal port 8082, host port 8082)
  taskmanager-frontend → Nginx/React (internal port 80,   host port 3000)

================================================================================
3. TECHNOLOGY STACK
================================================================================

BACKEND
  Runtime          : Java 17 (Eclipse Temurin)
  Framework        : Spring Boot 3.2.0
  Security         : Spring Security 6 + JWT (jjwt 0.11.5)
  Persistence      : Spring Data JPA + Hibernate 6
  Validation       : Jakarta Bean Validation (@Valid, @NotNull, @Email)
  API Docs         : SpringDoc OpenAPI 3 / Swagger UI 2.3.0
  Build Tool       : Apache Maven 3.9.5
  Health Check     : Spring Boot Actuator

FRONTEND
  Framework        : React 18.2
  Routing          : React Router DOM 6.21
  HTTP Client      : Axios 1.6.2
  State Management : React Context API
  Build Tool       : Create React App (react-scripts 5)
  Web Server       : Nginx Alpine (production container)

DATABASE
  Engine           : MySQL 8.0
  ORM              : Hibernate (DDL auto-update)
  Test DB          : H2 In-Memory (unit tests only)

DEVOPS & DEPLOYMENT
  Containerization : Docker + Docker Compose
  CI-Ready         : Maven Wrapper, multi-stage Dockerfiles
  Reverse Proxy    : Nginx (API proxy + SPA routing)

TESTING
  Unit Testing     : JUnit 5 + Mockito
  Web Layer Tests  : Spring MockMvc (@WebMvcTest)
  Security Tests   : Spring Security Test (@WithMockUser)
  Assertions       : AssertJ

================================================================================
4. CORE FEATURES
================================================================================

AUTHENTICATION & AUTHORIZATION
  [x] User registration with email uniqueness validation
  [x] Secure login returning signed JWT (HS256, 24h expiry)
  [x] BCrypt password hashing (strength 10)
  [x] Forgot password — UUID reset token (30-minute expiry)
  [x] Reset password — token validation, single-use enforcement
  [x] Role-based access: ADMIN and MEMBER
  [x] Method-level security with @PreAuthorize annotations

PROJECT MANAGEMENT
  [x] Create, update, delete projects (ADMIN)
  [x] View all projects (ADMIN) or accessible projects (MEMBER)
  [x] Add and remove team members per project (ADMIN)
  [x] Project member deduplication enforcement

TASK MANAGEMENT
  [x] Create tasks with title, description, status, due date (ADMIN)
  [x] Assign tasks to team members (ADMIN)
  [x] Update task status: TODO → IN_PROGRESS → DONE (ADMIN + MEMBER)
  [x] Full task update and deletion (ADMIN)
  [x] View all tasks across projects (ADMIN)
  [x] View only assigned tasks (MEMBER)

DASHBOARD & ANALYTICS
  [x] Total tasks count
  [x] Completed tasks count
  [x] In-progress tasks count
  [x] Pending (TODO) tasks count
  [x] Overdue tasks count (past due date, not DONE)
  [x] Role-aware: ADMIN sees all, MEMBER sees own tasks

USER MANAGEMENT
  [x] List all users (ADMIN)
  [x] Get user by ID
  [x] Get current authenticated user profile

DEVELOPER EXPERIENCE
  [x] Interactive Swagger UI with JWT authorization
  [x] Global exception handling with structured error responses
  [x] CORS configured for cross-origin frontend requests
  [x] Auto-seeded default admin account on first startup
  [x] Docker Compose one-command full-stack launch

================================================================================
5. SECURITY MODEL
================================================================================

AUTHENTICATION MECHANISM
  Protocol  : HTTP Bearer Token (JWT)
  Algorithm : HMAC-SHA256 (HS256)
  Expiry    : 24 hours (86400000 ms), configurable via app.jwt.expiration
  Storage   : Client-side localStorage (frontend)

JWT PAYLOAD
  Subject   : User email address
  IssuedAt  : Token creation timestamp
  Expiry    : Creation time + expiration duration

AUTHORIZATION RULES
  Endpoint Pattern              | Required Role
  ------------------------------|------------------
  POST /api/auth/**             | Public (no auth)
  GET  /api/users/me            | ADMIN or MEMBER
  GET  /api/users               | ADMIN only
  POST /api/projects            | ADMIN only
  PUT  /api/projects/{id}       | ADMIN only
  DELETE /api/projects/{id}     | ADMIN only
  POST /api/projects/{id}/members/{uid} | ADMIN only
  DELETE /api/projects/{id}/members/{uid} | ADMIN only
  GET  /api/projects            | ADMIN or MEMBER
  POST /api/tasks               | ADMIN only
  PUT  /api/tasks/{id}          | ADMIN only
  DELETE /api/tasks/{id}        | ADMIN only
  PATCH /api/tasks/{id}/status  | ADMIN or MEMBER
  GET  /api/tasks/**            | ADMIN or MEMBER
  GET  /swagger-ui/**           | Public
  GET  /v3/api-docs/**          | Public
  GET  /actuator/health         | Public

PASSWORD RESET SECURITY
  - Reset tokens are UUID v4 (cryptographically random)
  - Tokens expire after 30 minutes
  - Tokens are single-use (marked used after consumption)
  - All existing tokens for a user are invalidated on new request
  - Passwords stored as BCrypt hash (never plaintext)

FILTER CHAIN ORDER
  1. JwtAuthFilter (OncePerRequestFilter)
     - Extracts Bearer token from Authorization header
     - Validates signature and expiry
     - Loads UserDetails and sets SecurityContext
  2. Spring Security authorization checks
  3. @PreAuthorize method-level enforcement

================================================================================
6. PROJECT STRUCTURE
================================================================================

Task-Management-System-Project/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/taskmanager/
│   │   │   │   ├── TaskManagerApplication.java     (Entry point)
│   │   │   │   ├── config/
│   │   │   │   │   ├── SecurityConfig.java         (JWT filter chain, CORS)
│   │   │   │   │   ├── SwaggerConfig.java          (OpenAPI + Bearer auth)
│   │   │   │   │   └── DataSeeder.java             (Default admin seed)
│   │   │   │   ├── controller/
│   │   │   │   │   ├── AuthController.java
│   │   │   │   │   ├── UserController.java
│   │   │   │   │   ├── ProjectController.java
│   │   │   │   │   └── TaskController.java
│   │   │   │   ├── dto/
│   │   │   │   │   ├── AuthResponse.java
│   │   │   │   │   ├── LoginRequest.java
│   │   │   │   │   ├── RegisterRequest.java
│   │   │   │   │   ├── UserDTO.java
│   │   │   │   │   ├── ProjectDTO.java
│   │   │   │   │   ├── TaskDTO.java
│   │   │   │   │   ├── ForgotPasswordRequest.java
│   │   │   │   │   └── ResetPasswordRequest.java
│   │   │   │   ├── entity/
│   │   │   │   │   ├── User.java
│   │   │   │   │   ├── Project.java
│   │   │   │   │   ├── Task.java
│   │   │   │   │   ├── ProjectMember.java
│   │   │   │   │   └── PasswordResetToken.java
│   │   │   │   ├── exception/
│   │   │   │   │   ├── CustomException.java
│   │   │   │   │   ├── ResourceNotFoundException.java
│   │   │   │   │   └── GlobalExceptionHandler.java
│   │   │   │   ├── repository/
│   │   │   │   │   ├── UserRepository.java
│   │   │   │   │   ├── ProjectRepository.java
│   │   │   │   │   ├── TaskRepository.java
│   │   │   │   │   ├── ProjectMemberRepository.java
│   │   │   │   │   └── PasswordResetTokenRepository.java
│   │   │   │   ├── security/
│   │   │   │   │   ├── JwtUtil.java
│   │   │   │   │   ├── JwtAuthFilter.java
│   │   │   │   │   └── CustomUserDetailsService.java
│   │   │   │   └── service/
│   │   │   │       ├── AuthService.java
│   │   │   │       ├── UserService.java
│   │   │   │       ├── ProjectService.java
│   │   │   │       ├── TaskService.java
│   │   │   │       ├── PasswordResetService.java
│   │   │   │       └── impl/
│   │   │   │           ├── AuthServiceImpl.java
│   │   │   │           ├── UserServiceImpl.java
│   │   │   │           ├── ProjectServiceImpl.java
│   │   │   │           ├── TaskServiceImpl.java
│   │   │   │           └── PasswordResetServiceImpl.java
│   │   │   └── resources/
│   │   │       ├── application.properties
│   │   │       └── application-prod.properties
│   │   └── test/
│   │       ├── java/com/taskmanager/
│   │       │   ├── controller/   (AuthControllerTest, UserControllerTest,
│   │       │   │                  ProjectControllerTest, TaskControllerTest)
│   │       │   ├── service/      (AuthServiceImplTest, UserServiceImplTest,
│   │       │   │                  ProjectServiceImplTest, TaskServiceImplTest,
│   │       │   │                  PasswordResetServiceImplTest)
│   │       │   ├── security/     (JwtUtilTest)
│   │       │   └── exception/    (GlobalExceptionHandlerTest)
│   │       └── resources/
│   │           └── application.properties  (H2 test config)
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── public/
│   │   └── index.html
│   ├── src/
│   │   ├── components/
│   │   │   ├── Navbar.js
│   │   │   └── ProtectedRoute.js
│   │   ├── context/
│   │   │   └── AuthContext.js
│   │   ├── pages/
│   │   │   ├── Login.js
│   │   │   ├── Register.js
│   │   │   ├── Dashboard.js
│   │   │   ├── Projects.js
│   │   │   ├── Tasks.js
│   │   │   ├── ForgotPassword.js
│   │   │   └── ResetPassword.js
│   │   ├── services/
│   │   │   └── api.js
│   │   ├── App.js
│   │   └── index.js
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── docker-compose.yml
├── .gitignore
├── README.md
└── README.txt

================================================================================
7. DATA MODEL & ENTITY RELATIONSHIPS
================================================================================

  +------------------+       +---------------------+
  |      User        |       |      Project         |
  +------------------+       +---------------------+
  | id (PK)          |       | id (PK)              |
  | name             |       | name                 |
  | email (unique)   |       | description          |
  | password (BCrypt)|       | createdBy (FK→User)  |
  | role (ENUM)      |       +---------------------+
  +------------------+              |
         |                          |
         | 1                        | 1
         |                          |
         | *                        | *
  +------------------+       +---------------------+
  |  ProjectMember   |       |       Task           |
  +------------------+       +---------------------+
  | id (PK)          |       | id (PK)              |
  | user (FK→User)   |       | title                |
  | project(FK→Proj) |       | description          |
  +------------------+       | status (ENUM)        |
                             | dueDate              |
  +------------------+       | assignedTo (FK→User) |
  | PasswordReset    |       | project (FK→Project) |
  |    Token         |       +---------------------+
  +------------------+
  | id (PK)          |
  | token (UUID)     |   Task.Status  : TODO | IN_PROGRESS | DONE
  | user (FK→User)   |   User.Role    : ADMIN | MEMBER
  | expiresAt        |
  | used (boolean)   |
  +------------------+

Relationships:
  User         1 ──< ProjectMember >── * Project  (many-to-many via join table)
  User         1 ──< Task                          (one user has many tasks)
  Project      1 ──< Task                          (one project has many tasks)
  User         1 ──< PasswordResetToken            (one user, many tokens)

================================================================================
8. REST API REFERENCE
================================================================================

BASE URL (Docker) : http://localhost:8082/api
BASE URL (Local)  : http://localhost:8082/api

All protected endpoints require header:
  Authorization: Bearer <JWT_TOKEN>

------------------------------------------------------------------------
AUTH ENDPOINTS  (Public — no token required)
------------------------------------------------------------------------
POST   /api/auth/register
  Body: { "name": "string", "email": "string", "password": "string" }
  Returns: AuthResponse { token, type, id, name, email, role }

POST   /api/auth/login
  Body: { "email": "string", "password": "string" }
  Returns: AuthResponse { token, type, id, name, email, role }

POST   /api/auth/forgot-password
  Body: { "email": "string" }
  Returns: { "message": "...", "token": "uuid" }

POST   /api/auth/reset-password
  Body: { "token": "uuid", "newPassword": "string (min 6 chars)" }
  Returns: { "message": "Password reset successfully" }

------------------------------------------------------------------------
USER ENDPOINTS
------------------------------------------------------------------------
GET    /api/users/me              [ADMIN, MEMBER]
  Returns: UserDTO { id, name, email, role }

GET    /api/users                 [ADMIN only]
  Returns: List<UserDTO>

GET    /api/users/{id}            [ADMIN, MEMBER]
  Returns: UserDTO

------------------------------------------------------------------------
PROJECT ENDPOINTS
------------------------------------------------------------------------
GET    /api/projects              [ADMIN, MEMBER]
  ADMIN: returns all projects
  MEMBER: returns only accessible projects
  Returns: List<ProjectDTO>

POST   /api/projects              [ADMIN only]
  Body: { "name": "string", "description": "string" }
  Returns: ProjectDTO

GET    /api/projects/{id}         [ADMIN, MEMBER]
  Returns: ProjectDTO { id, name, description, createdBy, members, taskCount }

PUT    /api/projects/{id}         [ADMIN only]
  Body: { "name": "string", "description": "string" }
  Returns: ProjectDTO

DELETE /api/projects/{id}         [ADMIN only]
  Returns: 204 No Content

POST   /api/projects/{id}/members/{userId}    [ADMIN only]
  Returns: 200 OK

DELETE /api/projects/{id}/members/{userId}    [ADMIN only]
  Returns: 204 No Content

------------------------------------------------------------------------
TASK ENDPOINTS
------------------------------------------------------------------------
GET    /api/tasks/dashboard       [ADMIN, MEMBER]
  Returns: { total, completed, inProgress, todo, overdue }

GET    /api/tasks/my              [ADMIN, MEMBER]
  Returns: List<TaskDTO> (tasks assigned to current user)

GET    /api/tasks/project/{id}    [ADMIN, MEMBER]
  Returns: List<TaskDTO>

GET    /api/tasks/{id}            [ADMIN, MEMBER]
  Returns: TaskDTO

POST   /api/tasks                 [ADMIN only]
  Body: { "title", "description", "status", "dueDate",
          "projectId", "assignedToId" }
  Returns: TaskDTO

PUT    /api/tasks/{id}            [ADMIN only]
  Body: TaskDTO (full update)
  Returns: TaskDTO

PATCH  /api/tasks/{id}/status     [ADMIN, MEMBER]
  Param: ?status=TODO|IN_PROGRESS|DONE
  Returns: TaskDTO

DELETE /api/tasks/{id}            [ADMIN only]
  Returns: 204 No Content

------------------------------------------------------------------------
ERROR RESPONSE FORMAT
------------------------------------------------------------------------
All errors return a consistent JSON structure:
  {
    "message": "Human-readable error description",
    "status": 400 | 401 | 403 | 404 | 409 | 500
  }

Validation errors (400) return field-level map:
  {
    "email": "must be a well-formed email address",
    "password": "must not be null"
  }

================================================================================
9. AUTHENTICATION FLOW
================================================================================

REGISTRATION FLOW
  1. Client sends POST /api/auth/register with name, email, password
  2. Server validates email uniqueness
  3. Password encoded with BCrypt
  4. User saved to database with MEMBER role
  5. JWT token generated and returned immediately
  6. Client stores token in localStorage

LOGIN FLOW
  1. Client sends POST /api/auth/login with email, password
  2. AuthenticationManager validates credentials
  3. JWT token generated (24h expiry)
  4. AuthResponse returned with token + user metadata
  5. Client stores token, redirects to dashboard

REQUEST AUTHENTICATION FLOW
  1. Client includes "Authorization: Bearer <token>" header
  2. JwtAuthFilter intercepts every request
  3. Token extracted and validated (signature + expiry)
  4. UserDetails loaded from database
  5. Authentication set in SecurityContextHolder
  6. @PreAuthorize annotations evaluated against user roles

PASSWORD RESET FLOW
  1. Client sends POST /api/auth/forgot-password with email
  2. Server validates email exists
  3. All previous tokens for user deleted
  4. New UUID token created with 30-minute expiry
  5. Token returned in response (production: sent via email)
  6. Client sends POST /api/auth/reset-password with token + new password
  7. Server validates token: exists, not used, not expired
  8. Password updated with new BCrypt hash
  9. Token marked as used (cannot be reused)

================================================================================
10. RUNNING WITH DOCKER (PRODUCTION MODE)
================================================================================

PREREQUISITES
  - Docker Desktop installed and running
  - Ports 3000, 8082, 3307 available on host machine

STEP 1 — Navigate to project root
  cd Task-Management-System-Project

STEP 2 — Build and start all services
  docker-compose up --build

  This command will:
  - Pull MySQL 8.0 image
  - Build Spring Boot JAR (Maven multi-stage build ~2-3 min)
  - Build React production bundle (npm build ~1-2 min)
  - Start all 3 containers with health checks
  - MySQL health check ensures backend waits for DB readiness

STEP 3 — Verify all containers are running
  docker-compose ps
  (All 3 services should show status: Up)

STEP 4 — Access the application
  Frontend (Live App)  : http://localhost:3000
  Swagger UI           : http://localhost:8082/swagger-ui/index.html
  Backend Health       : http://localhost:8082/actuator/health
  MySQL (external)     : localhost:3307 (user: root, pass: root)

STEP 5 — Stop the application
  docker-compose down           (stops containers, preserves DB data)
  docker-compose down -v        (stops containers, deletes DB volume)

STEP 6 — Rebuild after code changes
  docker-compose up --build --force-recreate

CONTAINER DETAILS
  Name                    | Image              | Port Mapping
  ------------------------|--------------------|------------------
  taskmanager-mysql       | mysql:8.0          | 3307:3306
  taskmanager-backend     | custom (JRE 17)    | 8082:8082
  taskmanager-frontend    | custom (nginx)     | 3000:80

NETWORKING
  All containers share the default Docker bridge network.
  Frontend nginx proxies /api/* requests to backend:8082 internally.
  No direct browser-to-backend calls — all traffic through nginx.

================================================================================
11. RUNNING LOCALLY (DEVELOPMENT MODE)
================================================================================

PREREQUISITES
  - Java 17+ (verify: java -version)
  - Maven 3.9+ (verify: mvn -version)
  - Node.js 18+ (verify: node -v)
  - npm 9+ (verify: npm -v)
  - MySQL 8.0 running on localhost:3306

DATABASE SETUP
  mysql -u root -p
  CREATE DATABASE IF NOT EXISTS taskmanager_db;
  EXIT;

BACKEND SETUP
  cd backend

  Edit src/main/resources/application.properties:
    spring.datasource.username=<your_mysql_user>
    spring.datasource.password=<your_mysql_password>

  Start backend:
    mvn spring-boot:run

  Backend runs on: http://localhost:8082
  Swagger UI at:   http://localhost:8082/swagger-ui/index.html

FRONTEND SETUP
  cd frontend
  npm install
  npm start

  Frontend runs on: http://localhost:3000
  API calls go to:  http://localhost:8082/api (direct, no proxy)

================================================================================
12. ENVIRONMENT CONFIGURATION
================================================================================

BACKEND — application.properties (development)
  spring.datasource.url=jdbc:mysql://localhost:3306/taskmanager_db
  spring.datasource.username=root
  spring.datasource.password=<password>
  spring.jpa.hibernate.ddl-auto=update
  app.jwt.secret=<256-bit-base64-secret>
  app.jwt.expiration=86400000
  server.port=8082

BACKEND — Docker environment variables (docker-compose.yml)
  SPRING_DATASOURCE_URL=jdbc:mysql://mysql:3306/taskmanager_db
  SPRING_DATASOURCE_USERNAME=root
  SPRING_DATASOURCE_PASSWORD=root
  APP_JWT_SECRET=<secret>
  APP_JWT_EXPIRATION=86400000
  SERVER_PORT=8082

FRONTEND — Build argument (Docker)
  REACT_APP_API_URL=""   (empty = nginx proxy handles routing)

FRONTEND — Local development
  REACT_APP_API_URL=http://localhost:8082/api

JWT SECRET GENERATION (production)
  Use a 256-bit (32-byte) Base64-encoded secret.
  Generate with: openssl rand -base64 32

================================================================================
13. DATABASE SETUP
================================================================================

SCHEMA (auto-generated by Hibernate on startup)
  Tables created automatically via spring.jpa.hibernate.ddl-auto=update

  users
    id BIGINT AUTO_INCREMENT PRIMARY KEY
    name VARCHAR(255) NOT NULL
    email VARCHAR(255) UNIQUE NOT NULL
    password VARCHAR(255) NOT NULL
    role ENUM('ADMIN','MEMBER') NOT NULL

  projects
    id BIGINT AUTO_INCREMENT PRIMARY KEY
    name VARCHAR(255) NOT NULL
    description TEXT
    created_by BIGINT REFERENCES users(id)

  tasks
    id BIGINT AUTO_INCREMENT PRIMARY KEY
    title VARCHAR(255) NOT NULL
    description TEXT
    status ENUM('TODO','IN_PROGRESS','DONE') NOT NULL
    due_date DATE
    assigned_to BIGINT REFERENCES users(id)
    project_id BIGINT REFERENCES projects(id)

  project_members
    id BIGINT AUTO_INCREMENT PRIMARY KEY
    user_id BIGINT REFERENCES users(id)
    project_id BIGINT REFERENCES projects(id)
    UNIQUE(user_id, project_id)

  password_reset_tokens
    id BIGINT AUTO_INCREMENT PRIMARY KEY
    token VARCHAR(255) UNIQUE NOT NULL
    user_id BIGINT REFERENCES users(id)
    expires_at DATETIME NOT NULL
    used BOOLEAN DEFAULT FALSE

SEED DATA (auto-inserted by DataSeeder on first startup)
  Email    : admin@taskmanager.com
  Password : admin123 (BCrypt encoded)
  Role     : ADMIN

================================================================================
14. UNIT TESTING
================================================================================

RUN ALL TESTS
  cd backend
  mvn test

  Tests use H2 in-memory database — no MySQL required.
  Test config: src/test/resources/application.properties

TEST COVERAGE SUMMARY
  Class                        | Tests | Coverage Area
  -----------------------------|-------|----------------------------------
  JwtUtilTest                  |   6   | Token generation, validation,
                               |       | expiry, username extraction
  AuthServiceImplTest          |   4   | Register, login, duplicate email,
                               |       | null role default
  UserServiceImplTest          |   7   | CRUD, DTO mapping, not-found cases
  ProjectServiceImplTest       |  10   | CRUD, member add/remove,
                               |       | role-based project access
  TaskServiceImplTest          |  13   | CRUD, status update, dashboard
                               |       | stats (admin vs member)
  PasswordResetServiceImplTest |   5   | Token generation, validation,
                               |       | expiry, used-token rejection
  AuthControllerTest           |   5   | Register/login HTTP, validation,
                               |       | conflict response
  UserControllerTest           |   5   | /me, /all (ADMIN), /id,
                               |       | role enforcement, 401
  ProjectControllerTest        |   8   | CRUD HTTP, member endpoints,
                               |       | MEMBER forbidden cases
  TaskControllerTest           |   9   | CRUD HTTP, status patch,
                               |       | dashboard, role enforcement
  GlobalExceptionHandlerTest   |   4   | CustomException, 404, 400
                               |       | validation, 500 generic
  -----------------------------|-------|----------------------------------
  TOTAL                        |  76   |

TEST PATTERNS USED
  - @ExtendWith(MockitoExtension.class) for service layer tests
  - @WebMvcTest + MockMvc for controller layer tests
  - @WithMockUser for security context simulation
  - Manual constructor injection (avoids @InjectMocks ambiguity)
  - AssertJ fluent assertions throughout

================================================================================
15. API DOCUMENTATION (SWAGGER)
================================================================================

URL: http://localhost:8082/swagger-ui/index.html

FEATURES
  - All 20+ endpoints documented with request/response schemas
  - JWT Bearer authentication built into Swagger UI
  - Try-it-out functionality for all endpoints
  - Grouped by controller tag (Auth, Users, Projects, Tasks)
  - Request body examples and validation constraints shown

HOW TO USE SWAGGER WITH AUTHENTICATION
  Step 1: Expand POST /api/auth/login
  Step 2: Click "Try it out"
  Step 3: Enter credentials:
            { "email": "admin@taskmanager.com", "password": "admin123" }
  Step 4: Click Execute
  Step 5: Copy the "token" value from the response body
  Step 6: Click the "Authorize" button (lock icon, top right)
  Step 7: In the "Value" field enter: <paste token here>
  Step 8: Click Authorize → Close
  Step 9: All secured endpoints now work with your token

OPENAPI SPEC
  JSON: http://localhost:8082/v3/api-docs
  YAML: http://localhost:8082/v3/api-docs.yaml

================================================================================
16. DEFAULT CREDENTIALS
================================================================================

ADMIN ACCOUNT (auto-seeded on first startup)
  Email    : admin@taskmanager.com
  Password : admin123
  Role     : ADMIN
  Access   : Full system access — create projects, tasks, manage members,
             view all users and all tasks

MEMBER ACCOUNT (register via /register page or API)
  Role     : MEMBER (default for all new registrations)
  Access   : View assigned tasks, update task status,
             view accessible projects

================================================================================
17. DEPLOYMENT NOTES
================================================================================

DOCKER PRODUCTION CHECKLIST
  [ ] Change MySQL root password in docker-compose.yml
  [ ] Generate a strong JWT secret (openssl rand -base64 32)
  [ ] Set SPRING_PROFILES_ACTIVE=prod for production profile
  [ ] Remove "token" field from forgot-password response
      (send via email in production using Spring Mail / SendGrid)
  [ ] Enable HTTPS via reverse proxy (Nginx/Traefik with SSL cert)
  [ ] Set appropriate CORS origins (not wildcard)
  [ ] Configure log aggregation (ELK / CloudWatch)
  [ ] Set up database backups for mysql_data volume

RAILWAY DEPLOYMENT
  1. Push repository to GitHub
  2. Create new Railway project → Deploy from GitHub
  3. Add MySQL plugin → Railway auto-injects DB env vars
  4. Backend service: root dir = backend, add env vars
  5. Frontend service: root dir = frontend, add REACT_APP_API_URL
  6. Both services get public HTTPS URLs automatically

SCALING CONSIDERATIONS
  - Backend is stateless (JWT) → horizontally scalable
  - Add Redis for token blacklisting in multi-instance setup
  - Use connection pooling (HikariCP, already included via Spring Boot)
  - Frontend static assets can be served from CDN

================================================================================
18. KNOWN LIMITATIONS & FUTURE ROADMAP
================================================================================

CURRENT LIMITATIONS
  - Password reset token delivered in API response (not via email)
    → Production: integrate Spring Mail + SMTP / SendGrid
  - No real-time notifications (task assignments, status changes)
    → Future: WebSocket / Server-Sent Events
  - No file attachments on tasks
  - No task comments or activity log
  - No pagination on list endpoints (suitable for small-medium teams)

FUTURE ROADMAP
  v1.1 — Email Integration
    - Spring Mail for password reset emails
    - Task assignment notification emails

  v1.2 — Enhanced Task Management
    - Task comments and activity timeline
    - File attachments (S3 / MinIO)
    - Task priority levels (LOW, MEDIUM, HIGH, CRITICAL)
    - Task labels and filtering

  v1.3 — Real-time Features
    - WebSocket notifications for task updates
    - Live dashboard refresh
    - Team activity feed

  v1.4 — Advanced Analytics
    - Project progress charts (Chart.js / Recharts)
    - Team velocity metrics
    - Burndown charts
    - Export reports to PDF/CSV

  v2.0 — Enterprise Features
    - Multi-tenant organization support
    - SSO / OAuth2 (Google, GitHub)
    - Audit logging
    - API rate limiting
    - Kubernetes deployment manifests

================================================================================
  Team Task Manager v1.0.0
  Built with Spring Boot 3.2 + React 18 + MySQL 8 + Docker
  Live URL  : http://localhost:3000
  Swagger   : http://localhost:8082/swagger-ui/index.html
================================================================================

# Team Task Manager

Full-stack task management app — Spring Boot + React + MySQL + JWT.

## Stack
- **Backend**: Java 17, Spring Boot 3.2, Spring Security, JWT, Swagger/OpenAPI 3
- **Frontend**: React 18, React Router, Axios
- **Database**: MySQL (H2 for tests)
- **Deploy**: Railway (Docker)

## Project Structure
```
Task-Management-System-Project/
├── backend/          # Spring Boot app
│   ├── src/main/java/com/taskmanager/
│   │   ├── config/       SecurityConfig
│   │   ├── controller/   AuthController, ProjectController, TaskController, UserController
│   │   ├── dto/          UserDTO, ProjectDTO, TaskDTO, AuthResponse, LoginRequest, RegisterRequest
│   │   ├── entity/       User, Project, Task, ProjectMember
│   │   ├── exception/    GlobalExceptionHandler, CustomException, ResourceNotFoundException
│   │   ├── repository/   UserRepository, ProjectRepository, TaskRepository, ProjectMemberRepository
│   │   ├── security/     JwtUtil, JwtAuthFilter, CustomUserDetailsService
│   │   └── service/      interfaces + impl/
│   └── Dockerfile
└── frontend/         # React app
    ├── src/
    │   ├── context/  AuthContext
    │   ├── pages/    Login, Register, Dashboard, Projects, Tasks
    │   ├── services/ api.js
    │   └── components/ Navbar, ProtectedRoute
    └── Dockerfile
```

## Local Development

### Prerequisites
- Java 17+, Maven 3.9+
- Node 18+
- MySQL running on port 3306

### Backend
```bash
cd backend
# Update src/main/resources/application.properties with your DB credentials
mvn spring-boot:run
# Runs on http://localhost:8080
```

### Frontend
```bash
cd frontend
npm install
npm start
# Runs on http://localhost:3000
```

## Swagger UI

Once the backend is running, open:

```
http://localhost:8080/swagger-ui/index.html
```

- All endpoints are documented with request/response schemas
- Click "Authorize" and paste your JWT token (from `/api/auth/login`) to test protected endpoints
- Token format: `Bearer <your-token>` — just paste the raw token, the `Bearer` prefix is added automatically

## Running Tests

```bash
cd backend
mvn test
```

Tests use H2 in-memory database — no MySQL required. Coverage includes:

| Layer | Tests |
|-------|-------|
| `JwtUtil` | token generation, extraction, validation, expiry |
| `AuthServiceImpl` | register, login, duplicate email, null role |
| `UserServiceImpl` | getAllUsers, getUserById, getCurrentUser, toDTO |
| `ProjectServiceImpl` | CRUD, addMember, removeMember, role-based access |
| `TaskServiceImpl` | CRUD, status update, dashboard stats (admin/member) |
| `AuthController` | register/login success, validation errors, conflict |
| `UserController` | /me, /all (ADMIN only), /id, unauthenticated |
| `ProjectController` | CRUD, member management, role enforcement |
| `TaskController` | CRUD, status patch, dashboard, role enforcement |
| `GlobalExceptionHandler` | CustomException, 404, 400 validation, 500 |

## API Endpoints

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | /api/auth/register | Public | Register user |
| POST | /api/auth/login | Public | Login |
| GET | /api/users | ADMIN | List all users |
| GET | /api/users/me | ALL | Current user |
| GET | /api/projects | ALL | List projects |
| POST | /api/projects | ADMIN | Create project |
| POST | /api/projects/{id}/members/{uid} | ADMIN | Add member |
| DELETE | /api/projects/{id}/members/{uid} | ADMIN | Remove member |
| GET | /api/tasks/project/{id} | ALL | Tasks by project |
| GET | /api/tasks/my | ALL | My tasks |
| POST | /api/tasks | ADMIN | Create task |
| PATCH | /api/tasks/{id}/status | ALL | Update status |
| DELETE | /api/tasks/{id} | ADMIN | Delete task |
| GET | /api/tasks/dashboard | ALL | Dashboard stats |

## Deploy to Railway

1. Push this repo to GitHub
2. Go to [railway.app](https://railway.app) → New Project → Deploy from GitHub
3. Add a **MySQL** plugin to your project
4. Deploy the **backend** service:
   - Set root directory: `backend`
   - Add env vars: `DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`, `JWT_SECRET`, `SPRING_PROFILES_ACTIVE=prod`
5. Deploy the **frontend** service:
   - Set root directory: `frontend`
   - Add env var: `REACT_APP_API_URL=<your-backend-railway-url>`

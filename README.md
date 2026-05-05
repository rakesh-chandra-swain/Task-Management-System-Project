# Team Task Manager

Full-stack task management app — Spring Boot + React + MySQL + JWT.

## Stack
- **Backend**: Java 17, Spring Boot 3.2, Spring Security, JWT
- **Frontend**: React 18, React Router, Axios
- **Database**: MySQL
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

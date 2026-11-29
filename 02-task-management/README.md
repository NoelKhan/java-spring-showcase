# Task Management System

A Spring Boot REST API with a React front end for managing projects, tasks and comments.

## Features

- Register and log in with JWT; passwords hashed with BCrypt
- Roles: users work on tasks, managers create and edit projects, admins can delete them.
  The first account to register is the admin; everyone after is a user until an admin
  changes their role (`PUT /api/users/{id}`)
- Projects with members; tasks with status, priority, assignee, due date and tags
- Comments on tasks; search and filtering by status, priority, assignee and overdue
- Flyway database migrations, Actuator health and metrics, OpenAPI docs

Not finished: file attachments (the table and entity exist, there is no upload endpoint),
live updates (the back end has a WebSocket endpoint the front end doesn't use yet) and
Redis caching (configured, not used).

## Stack

- **Back end:** Java 21, Spring Boot 3.5 (Web, Security, Data JPA, Validation, WebSocket,
  Mail, Actuator), PostgreSQL, Flyway, JJWT, MapStruct, Lombok, Maven
- **Front end:** React 19, TypeScript, Vite, React Router, TanStack Query, Tailwind CSS, Axios
- **Local setup:** Docker Compose (PostgreSQL, Redis, API, nginx-served front end)

## Run it with Docker Compose

```bash
cp .env.example .env
docker compose up --build
```

- Front end: http://localhost:3000
- API: http://localhost:8080
- API docs: http://localhost:8080/swagger-ui.html

## Run it without Docker

PostgreSQL and Redis need to be running, and `DB_PASSWORD` must be set.

```bash
cd backend && DB_PASSWORD=password mvn spring-boot:run
```

```bash
cd frontend && npm ci && npm run dev
```

The front end reads the API address from `VITE_API_BASE_URL` (default `http://localhost:8080/api`).
Other settings, with their defaults, are in `backend/src/main/resources/application.yml`.

## API

### Auth

```
POST   /api/auth/register
POST   /api/auth/login
```

### Comment

```
POST   /api/comments
GET    /api/comments/{id}
GET    /api/comments/task/{taskId}
GET    /api/comments/author/{authorId}
GET    /api/comments/task/{taskId}/recent
PUT    /api/comments/{id}
DELETE /api/comments/{id}
```

### Project

```
POST   /api/projects
GET    /api/projects/{id}
GET    /api/projects
GET    /api/projects/user/{userId}
GET    /api/projects/owner/{ownerId}
GET    /api/projects/my-projects
GET    /api/projects/status/{status}
GET    /api/projects/search
GET    /api/projects/overdue
PUT    /api/projects/{id}
DELETE /api/projects/{id}
POST   /api/projects/{projectId}/members/{userId}
DELETE /api/projects/{projectId}/members/{userId}
```

### Task

```
POST   /api/tasks
GET    /api/tasks/{id}
GET    /api/tasks
GET    /api/tasks/project/{projectId}
GET    /api/tasks/assignee/{assigneeId}
GET    /api/tasks/my-tasks
GET    /api/tasks/status/{status}
GET    /api/tasks/priority/{priority}
GET    /api/tasks/overdue
GET    /api/tasks/search
PUT    /api/tasks/{id}
PATCH  /api/tasks/{id}/status
PATCH  /api/tasks/{taskId}/assign/{assigneeId}
DELETE /api/tasks/{id}
GET    /api/tasks/stats/active-count
```

### User

```
GET    /api/users/me
GET    /api/users/{id}
GET    /api/users
GET    /api/users/active
GET    /api/users/search
GET    /api/users/project/{projectId}
PUT    /api/users/{id}
DELETE /api/users/{id}
GET    /api/users/stats/active-count
```

## 🗄️ Database Schema

### Core Tables

```sql
-- Users table
CREATE TABLE users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    first_name VARCHAR(50),
    last_name VARCHAR(50),
    role VARCHAR(20) NOT NULL,
    avatar_url VARCHAR(255),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Projects table
CREATE TABLE projects (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    owner_id BIGINT REFERENCES users(id),
    status VARCHAR(20) NOT NULL,
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Tasks table
CREATE TABLE tasks (
    id BIGSERIAL PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    description TEXT,
    project_id BIGINT REFERENCES projects(id),
    assignee_id BIGINT REFERENCES users(id),
    reporter_id BIGINT REFERENCES users(id),
    status VARCHAR(20) NOT NULL,
    priority VARCHAR(20) NOT NULL,
    due_date TIMESTAMP,
    estimated_hours DECIMAL(5,2),
    actual_hours DECIMAL(5,2),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Comments table
CREATE TABLE comments (
    id BIGSERIAL PRIMARY KEY,
    task_id BIGINT REFERENCES tasks(id),
    user_id BIGINT REFERENCES users(id),
    content TEXT NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Project members table
CREATE TABLE project_members (
    project_id BIGINT REFERENCES projects(id),
    user_id BIGINT REFERENCES users(id),
    role VARCHAR(20) NOT NULL,
    joined_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (project_id, user_id)
);
```

## Tests

```bash
cd backend && mvn verify
```

```bash
cd frontend && npm run lint && npm run build
```

## License

MIT

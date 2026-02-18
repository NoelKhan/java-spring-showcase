# Task Management System - Full-Stack Application

A comprehensive task management application built with Spring Boot and React, demonstrating full CRUD operations, real-time updates, and modern security practices.

## 🎯 Project Overview

This is a production-ready task management system that allows teams to collaborate on projects, assign tasks, track progress, and communicate in real-time.

## 🏗️ Architecture

```
┌─────────────────┐         ┌─────────────────┐
│                 │         │                 │
│  React Frontend │────────▶│  Spring Boot    │
│   (TypeScript)  │  REST   │    Backend      │
│                 │  API    │                 │
└─────────────────┘         └────────┬────────┘
                                     │
                    ┌────────────────┼────────────────┐
                    │                │                │
              ┌─────▼─────┐   ┌────▼─────┐   ┌─────▼─────┐
              │           │   │          │   │           │
              │PostgreSQL │   │  Redis   │   │ WebSocket │
              │           │   │  Cache   │   │           │
              └───────────┘   └──────────┘   └───────────┘
```

## 📋 Features

### User Management

- ✅ User registration and login
- ✅ JWT-based authentication
- ✅ Role-based access control (Admin, Manager, User)
- ✅ User profile management
- ✅ Password reset functionality

### Task Management

- ✅ Create, read, update, delete tasks
- ✅ Assign tasks to users
- ✅ Set priorities (High, Medium, Low)
- ✅ Task status tracking (To Do, In Progress, Done)
- ✅ Due dates and reminders
- ✅ Task categories/labels
- ✅ File attachments
- ✅ Task comments and discussions

### Project Management

- ✅ Create and manage projects
- ✅ Project members and roles
- ✅ Project dashboard
- ✅ Progress tracking
- ✅ Timeline view

### Real-time Features

- ✅ Live task updates via WebSocket
- ✅ Real-time notifications
- ✅ Online user presence
- ✅ Collaborative editing indicators

### Search & Filter

- ✅ Advanced task search
- ✅ Filter by status, priority, assignee
- ✅ Sort by various criteria
- ✅ Saved filters

### Analytics

- ✅ Task completion statistics
- ✅ User productivity metrics
- ✅ Project progress charts
- ✅ Time tracking

## 🛠️ Technology Stack

### Backend

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security + JWT**
- **Spring Data JPA**
- **Spring WebSocket**
- **PostgreSQL**
- **Redis** (caching)
- **Lombok**
- **MapStruct** (DTO mapping)
- **Maven**

### Frontend

- **React 18**
- **TypeScript**
- **Vite**
- **React Router v6**
- **Axios** (HTTP client)
- **Socket.io-client** (WebSocket)
- **React Query** (state management)
- **Tailwind CSS**
- **Shadcn UI** (components)
- **React Hook Form** (forms)
- **Zod** (validation)

### DevOps

- **Docker & Docker Compose**
- **GitHub Actions** (CI/CD)
- **Nginx** (reverse proxy)

## 📁 Project Structure

```
02-task-management/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/taskmanager/
│   │   │   │   ├── config/           # Configuration classes
│   │   │   │   ├── controller/       # REST controllers
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── repository/      # Spring Data repositories
│   │   │   │   ├── service/         # Business logic
│   │   │   │   ├── security/        # Security configuration
│   │   │   │   ├── websocket/       # WebSocket handlers
│   │   │   │   ├── exception/       # Custom exceptions
│   │   │   │   └── util/            # Utility classes
│   │   │   └── resources/
│   │   │       ├── application.yml
│   │   │       └── db/migration/    # Flyway migrations
│   │   └── test/                    # Unit & integration tests
│   ├── pom.xml
│   └── Dockerfile
│
├── frontend/
│   ├── src/
│   │   ├── components/              # React components
│   │   ├── pages/                   # Page components
│   │   ├── services/                # API services
│   │   ├── hooks/                   # Custom hooks
│   │   ├── context/                 # React context
│   │   ├── utils/                   # Utility functions
│   │   ├── types/                   # TypeScript types
│   │   └── App.tsx
│   ├── package.json
│   └── Dockerfile
│
├── docker-compose.yml
├── .env.example
└── README.md
```

## 🚀 Quick Start

### Prerequisites

- Java 17 or higher
- Node.js 18 or higher
- Docker & Docker Compose
- PostgreSQL (or use Docker)
- Redis (or use Docker)

### Using Docker Compose (Recommended)

```bash
# Clone and navigate
cd java-spring-showcase/02-task-management

# Copy environment file
cp .env.example .env

# Start all services
docker-compose up -d

# View logs
docker-compose logs -f
```

Application will be available at:

- Frontend: http://localhost:3000
- Backend API: http://localhost:8080
- API Docs: http://localhost:8080/swagger-ui.html

### Manual Setup

#### Backend Setup

```bash
cd backend

# Build the project
./mvnw clean install

# Run the application
./mvnw spring-boot:run
```

#### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

## 📚 API Documentation

### Authentication Endpoints

```
POST   /api/auth/register          - Register new user
POST   /api/auth/login             - Login
POST   /api/auth/refresh           - Refresh token
POST   /api/auth/logout            - Logout
POST   /api/auth/forgot-password   - Request password reset
POST   /api/auth/reset-password    - Reset password
```

### User Endpoints

```
GET    /api/users                  - Get all users (admin)
GET    /api/users/{id}             - Get user by ID
PUT    /api/users/{id}             - Update user
DELETE /api/users/{id}             - Delete user (admin)
GET    /api/users/me               - Get current user
PUT    /api/users/me/profile       - Update profile
PUT    /api/users/me/password      - Change password
```

### Project Endpoints

```
GET    /api/projects               - Get all projects
POST   /api/projects               - Create project
GET    /api/projects/{id}          - Get project by ID
PUT    /api/projects/{id}          - Update project
DELETE /api/projects/{id}          - Delete project
POST   /api/projects/{id}/members  - Add member
DELETE /api/projects/{id}/members/{userId} - Remove member
```

### Task Endpoints

```
GET    /api/tasks                  - Get all tasks (with filters)
POST   /api/tasks                  - Create task
GET    /api/tasks/{id}             - Get task by ID
PUT    /api/tasks/{id}             - Update task
DELETE /api/tasks/{id}             - Delete task
POST   /api/tasks/{id}/assign      - Assign task
POST   /api/tasks/{id}/comments    - Add comment
GET    /api/tasks/{id}/comments    - Get comments
POST   /api/tasks/{id}/attachments - Upload attachment
```

### Analytics Endpoints

```
GET    /api/analytics/dashboard     - Dashboard stats
GET    /api/analytics/tasks/status  - Tasks by status
GET    /api/analytics/tasks/priority - Tasks by priority
GET    /api/analytics/user-productivity - User stats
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

## 🔒 Security Features

- **JWT Authentication** - Stateless authentication
- **Role-Based Access Control** - Admin, Manager, User roles
- **Password Encryption** - BCrypt hashing
- **CORS Configuration** - Controlled cross-origin requests
- **SQL Injection Prevention** - Parameterized queries
- **XSS Protection** - Content security policies
- **Rate Limiting** - Prevent abuse
- **HTTPS** - Encrypted communication (production)

## 🧪 Testing

```bash
# Backend tests
cd backend
./mvnw test

# Frontend tests
cd frontend
npm run test

# E2E tests
npm run test:e2e

# Code coverage
./mvnw test jacoco:report
```

## 📊 Performance

- **Caching** - Redis for frequently accessed data
- **Database Indexing** - Optimized queries
- **Connection Pooling** - Efficient DB connections
- **Lazy Loading** - React code splitting
- **Compression** - Gzip compression

## 🚢 Deployment

### Deploy to AWS

```bash
# Build Docker images
docker build -t task-manager-backend ./backend
docker build -t task-manager-frontend ./frontend

# Push to ECR
aws ecr get-login-password --region us-east-1 | docker login --username AWS --password-stdin <account>.dkr.ecr.us-east-1.amazonaws.com
docker push <account>.dkr.ecr.us-east-1.amazonaws.com/task-manager-backend
docker push <account>.dkr.ecr.us-east-1.amazonaws.com/task-manager-frontend

# Deploy to ECS/EKS
# (Use your deployment configuration)
```

## 📝 Environment Variables

### Backend (.env)

```properties
# Database
DB_HOST=localhost
DB_PORT=5432
DB_NAME=taskmanager
DB_USERNAME=postgres
DB_PASSWORD=password

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# JWT
JWT_SECRET=your-secret-key
JWT_EXPIRATION=86400000

# Email (optional)
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your-email
MAIL_PASSWORD=your-password
```

### Frontend (.env)

```properties
VITE_API_URL=http://localhost:8080/api
VITE_WS_URL=ws://localhost:8080/ws
```

## 🎨 Screenshots

(Add screenshots here after building)

## 📖 Additional Resources

- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [React Documentation](https://react.dev)
- [PostgreSQL Documentation](https://www.postgresql.org/docs/)
- [JWT.io](https://jwt.io/)

## 🤝 Contributing

This is a learning project. Feel free to:

- Add new features
- Improve performance
- Fix bugs
- Enhance documentation

## 📄 License

MIT License - free to use for learning and portfolio purposes

---

**Status:** Ready to build  
**Estimated Time:** 1-2 weeks  
**Complexity:** Intermediate  
**Portfolio Ready:** ✅ Yes

---

Let's build this! 🚀

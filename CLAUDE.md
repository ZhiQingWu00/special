# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

This is a volunteer mini-program (微信小程序) for special children service volunteers. It helps volunteers manage service profiles, access professional knowledge, practice scenario simulations, and track service logs.

**Tech Stack:**
- Frontend: Vue 3.4.0 + Ant Design Vue 4.2.0 + Vite 5.0.0
- Backend: Java 21 + Spring Boot 2.7.18 + MyBatis Plus 3.5.6
- Database: MySQL 8.0.42

## Common Commands

### Backend Development
```bash
cd backend
mvn spring-boot:run          # Start backend server (port 8081)
```

### Frontend Development
```bash
cd frontend
npm run dev                 # Start frontend dev server
npm run build               # Build for production
```

### Database Setup
```bash
mysql -u root -p123456 < mysql_design.sql
```

Database name: `special_children_volunteer`
Default credentials: root/123456 (see `backend/src/main/resources/application.yml`)

## Project Structure

```
wxapp/
├── backend/                 # Java Spring Boot backend
│   ├── src/main/java/com/example/volunteer/
│   │   ├── controller/     # REST API controllers
│   │   ├── service/        # Business logic layer
│   │   │   └── impl/      # Service implementations
│   │   ├── mapper/         # MyBatis data access layer
│   │   ├── model/         # Entity classes (database tables)
│   │   ├── dto/           # Data transfer objects
│   │   ├── vo/            # View objects
│   │   ├── filter/         # JWT authentication filter
│   │   ├── config/         # Configuration classes
│   │   └── utils/         # Utility classes (JWT, WeChat)
│   └── src/main/resources/
│       └── application.yml  # Backend configuration
└── frontend/               # Vue 3 frontend
    ├── src/
    │   ├── views/          # Page components
    │   ├── components/     # Reusable components
    │   ├── router/         # Vue Router configuration
    │   └── utils/         # HTTP request utilities
    └── vite.config.js      # Vite configuration
```

## Core Modules

### 1. User Management (`UserController`, `AuthService`)
- Registration (phone/SMS + WeChat OAuth)
- Login (JWT-based authentication)
- User profile management
- Role-based access control (RBAC)

### 2. Profile Management (`ProfileController`)
- Create/view/edit child service profiles
- Fields: child name, age, disability types (JSON), preferences, sensitive points, communication methods

### 3. Information Library (`InformationController`)
- Categorized professional knowledge
- Smart recommendation based on profile's disability types
- Search and filtering

### 4. Scenario Simulation (`ScenarioController`)
- Interactive scenario-based learning
- Multiple-choice response selection
- Record user simulation history

### 5. Service Logs (`ServiceLogController`)
- Create/view/edit service logs
- Growth track analysis and visualization

### 6. Feedback (`FeedbackController`)
- Collect usefulness ratings on information items

## API Conventions

- All API paths prefixed with `/api/v1/`
- RESTful design with appropriate HTTP methods
- JWT authentication required for most endpoints (via `JwtAuthenticationFilter`)
- Request body format: JSON
- Response format:
```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## Key Configuration Files

- **Backend config:** `backend/src/main/resources/application.yml`
  - Database connection, JWT secret, WeChat app credentials, file upload paths
- **Frontend config:** `frontend/vite.config.js`
  - Build configuration, dev server settings
- **Frontend router:** `frontend/src/router/index.js`
  - Route definitions with authentication guards

## Database Notes

- Uses JSON columns for arrays (e.g., `disability_type` in profile table, `disability_types` in information table)
- Uses `JSON_EXTRACT` for JSON field indexing
- Foreign key cascading deletes enabled
- Default charset: `utf8mb4_unicode_ci`

## Important Backend Patterns

- **Service Layer Pattern:** Business logic in `service/` interfaces with implementations in `service/impl/`
- **DTO Pattern:** Use `dto/` for request/response data structures
- **VO Pattern:** Use `vo/` for view-specific response objects
- **MyBatis Plus:** Uses `BaseMapper<T>` for CRUD operations

## Frontend Patterns

- **Route Guards:** Authentication check in `router/index.js` redirects to login if no token
- **Axios Interceptors:** Request/response handling in `utils/request.js`
- **Component Naming:** Views use PascalCase with "View" suffix (e.g., `ArchivesView.vue`)

## File Upload

- Upload directory: `backend/uploads/`
- Access URL prefix: `http://localhost:8081/uploads/`
- Configured in `application.yml` under `file.upload.path` and `file.access.url`

## WeChat Integration

- WeChat mini-program credentials in `application.yml` under `wechat.appid` and `wechat.secret`
- `WechatUtils` class handles WeChat OAuth flows

## Development Notes

- Backend runs on port 8081
- Frontend proxy configuration needed for API calls during development
- Database must be created before running backend
- JWT tokens expire after 24 hours (configurable in `application.yml`)

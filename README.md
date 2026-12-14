# EURAXESS Africa

### Research Network & Contact Management Platform

![Java](https://img.shields.io/badge/Java-21-ED8B00?style=flat-square&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Angular](https://img.shields.io/badge/Angular-20-DD0031?style=flat-square&logo=angular&logoColor=white)
![TypeScript](https://img.shields.io/badge/TypeScript-5.8-3178C6?style=flat-square&logo=typescript&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)
![Architecture](https://img.shields.io/badge/Architecture-Modular%20Monolith-6DB33F?style=flat-square)
![Security](https://img.shields.io/badge/Security-JWT%20%7C%20RBAC-00599C?style=flat-square)

## Project Overview

EURAXESS Africa is a full-stack web application designed
to centralize, manage, explore and visualize professional
and research-related contact data across Africa.

The platform provides a unified environment for contact
management, geographic data visualization, advanced search,
bulk data processing and user administration.

Built with Java, Spring Boot and Angular, the application
adopts a modular architecture focused on maintainability,
separation of concerns, security and future extensibility.

## Key Features

### Contact Management

- Centralized contact database.
- Contact creation, modification and management.
- Contact classification through tags.
- Advanced filtering, sorting and pagination.
- Global search across contact records.

### Interactive Dashboards

- Dedicated dashboards for administrators and standard users.
- Interactive geographic visualization of African countries.
- Country-based contact distribution.
- Statistical indicators and data visualization.
- Monthly contact evolution and recent activity.

### Advanced Search

- Multi-criteria contact search.
- Dynamic filtering and tag-based selection.
- Configurable sorting and pagination.
- Integration between search results and data export.

### Data Import & Export

- Bulk contact import from CSV and Excel files.
- Downloadable import templates.
- Row-level data validation and error reporting.
- Duplicate handling through CREATE_ONLY and UPSERT modes.
- Import and export history tracking.
- Filtered data export in CSV and XLSX formats.

### Authentication & Administration

- Stateless JWT-based authentication.
- Role-Based Access Control (RBAC).
- Administrator and standard user roles.
- Secure password hashing using BCrypt.
- User account creation and activation management.
- Password management.
- Angular route guards and HTTP authentication interceptors.

## System Architecture

The application follows a client-server architecture
with a modular Spring Boot backend and an Angular frontend.

```mermaid
flowchart TD
    U[Users and Administrators]
    F[Angular Frontend]
    API[REST API - Spring Boot]
    SEC[Spring Security - JWT and RBAC]

    U --> F
    F -->|HTTP / JSON| API
    API --> SEC

    subgraph Backend[Modular Monolith - Spring Modulith]
        AUTH[Authentication]
        CONTACT[Contact Management]
        SEARCH[Advanced Search]
        DASH[Dashboard]
        IMP[Data Import]
        EXP[Data Export]
    end

    SEC --> AUTH
    SEC --> CONTACT
    SEC --> SEARCH
    SEC --> DASH
    SEC --> IMP
    SEC --> EXP

    AUTH --> DB[(PostgreSQL)]
    CONTACT --> DB
    SEARCH --> DB
    DASH --> DB
    IMP --> DB
    EXP --> DB
```

### Backend Architecture

The backend is organized as a **Modular Monolith**
using Spring Modulith.

Business capabilities are separated into dedicated
application modules, with explicit service interfaces,
internal implementations and data access components.

| Module | Responsibility |
|---|---|
| `auth` | Authentication, authorization and user administration |
| `contact` | Contact lifecycle and tag management |
| `search` | Advanced search, filtering and pagination |
| `dashboard` | Statistics and dashboard data aggregation |
| `importation` | Bulk import, validation and error tracking |
| `export` | Data extraction and file generation |

Each module organizes its responsibilities around:

- REST controllers
- Application services
- Data Transfer Objects (DTOs)
- Domain entities
- Repositories
- Exception handling

Internal implementations are separated from exposed
module interfaces to support encapsulation and
maintainability.

### Frontend Architecture

The Angular frontend follows a feature-based structure
with reusable components and centralized core services.

- Standalone Angular components
- Feature-based organization
- Lazy-loaded routes
- Services and dependency injection
- Reactive programming with RxJS
- Authentication and authorization guards
- HTTP interceptors
- Reusable UI and visualization components

## Technology Stack

| Layer | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4.1, Spring MVC |
| Architecture | Spring Modulith, Modular Monolith |
| Frontend | Angular 20, TypeScript, RxJS, SCSS |
| Database | PostgreSQL 18 |
| Persistence | Spring Data JPA, Hibernate |
| Database migrations | Flyway |
| Security | Spring Security, JWT, BCrypt, RBAC |
| API | REST, HTTP, JSON |
| Data processing | Apache Commons CSV, Apache POI |
| Visualization | Leaflet, SVG maps, reusable charts |
| Infrastructure | Docker Compose |
| Testing tools | Spring Boot Test, Jasmine, Karma |
| Build tools | Maven, npm, Angular CLI |
| Version control | Git, GitHub, Git Submodules |

## Repository Structure

```text
EURAXESS-Africa/
│
├── euraxess-africa-backend/
│   ├── src/main/java/com/euraxessafrica/
│   │   ├── auth/
│   │   ├── contact/
│   │   ├── dashboard/
│   │   ├── search/
│   │   ├── importation/
│   │   └── export/
│   │
│   ├── src/main/resources/
│   │   ├── db/migration/
│   │   └── application.properties
│   │
│   ├── src/test/
│   ├── compose.yaml
│   └── pom.xml
│
├── euraxess-africa-frontend/
│   ├── src/app/
│   │   ├── core/
│   │   ├── features/
│   │   ├── layout/
│   │   └── shared/
│   │
│   ├── public/
│   ├── angular.json
│   └── package.json
│
├── .gitmodules
└── README.md
```

The frontend is maintained in a dedicated repository
and integrated through a Git submodule.

[Frontend repository](https://github.com/Ghofranz/EURAXESS-Africa-Frontend)

## Security

The application implements authentication and
authorization mechanisms at both backend and frontend levels.

- Stateless JWT authentication with HS256 signing.
- BCrypt password hashing.
- Role-based authorization.
- Protected REST API endpoints.
- Method-level security support.
- Configurable Cross-Origin Resource Sharing (CORS).
- Client-side route protection.
- Request validation and structured exception handling.

Sensitive configuration values should be supplied
through environment variables or external configuration
rather than committed to version control.

## Getting Started

### Prerequisites

- Java Development Kit 21
- Node.js compatible with Angular 20
- npm
- Docker and Docker Compose
- Git

### 1. Clone the Repository

Clone the repository together with its frontend submodule:

```bash
git clone --recurse-submodules https://github.com/Ghofranz/EURAXESS-Africa.git

cd EURAXESS-Africa
```

For an existing clone:

```bash
git submodule update --init --recursive
```

### 2. Start PostgreSQL

```bash
cd euraxess-africa-backend

docker compose up -d
```

The PostgreSQL instance is configured to use port `5432`.

Database schema migrations are managed by Flyway.

### 3. Configure the Backend

Configure the database credentials and JWT signing secret
before starting the application.

The JWT secret must be Base64-encoded and decode to
at least 32 bytes.

A first administrator account can be initialized using
the bootstrap administrator configuration.

Relevant configuration properties:

| Property | Description |
|---|---|
| `spring.datasource.url` | Database connection URL |
| `spring.datasource.username` | Database username |
| `spring.datasource.password` | Database password |
| `app.security.jwt.secret` | JWT signing secret |
| `app.security.cors.allowed-origins` | Allowed frontend origins |
| `app.security.bootstrap-admin.enabled` | Initial administrator setup |

Administrator bootstrapping should be disabled
after the initial account has been created.

### 4. Run the Backend

Linux / macOS:

```bash
./mvnw spring-boot:run
```

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Backend URL:

```text
http://localhost:8080
```

### 5. Run the Frontend

Open a separate terminal from the repository root:

```bash
cd euraxess-africa-frontend

npm ci

npm start
```

Frontend URL:

```text
http://localhost:4200
```

## Testing & Build

### Backend Tests

```bash
./mvnw test
```

### Frontend Tests

```bash
npm test
```

### Backend Build

```bash
./mvnw clean package
```

### Frontend Build

```bash
npm run build
```

## Software Engineering Principles

The project emphasizes the following principles:

- Separation of concerns
- Modular software design
- Encapsulation of business logic
- Separation between API, application and persistence layers
- Reusable frontend components
- RESTful API design
- Database schema versioning
- Input validation and structured error handling
- Role-based security
- Maintainable and extensible code organization

## Author

**Ghofran Zouaghi**

Software Engineering Student

Interests: Full-Stack Development, Software Architecture,
Distributed Systems and Application Security.

[GitHub Profile](https://github.com/Ghofranz)

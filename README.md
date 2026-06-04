# Astryx — PC Configurator

Spring Boot 4 + React 19 web application for building and ordering custom PC configurations.

## Quick Start

### Prerequisites
- Docker & Docker Compose
- `.env` file with credentials (see below)

### Environment Variables

Create a `.env` file in the project root:

```env
DB_USER=postgres
DB_PASSWORD=your_password
GOOGLE_CLIENT_ID=your_google_client_id
GOOGLE_CLIENT_SECRET=your_google_client_secret
```

> Google OAuth2 is optional — leave `GOOGLE_CLIENT_ID` empty to disable it.

### Run with Docker Compose

```bash
docker compose up --build
```

The application starts on **http://localhost:8080**.

### Stop

```bash
docker compose down
```

## Swagger UI

Interactive API documentation is available at:

**http://localhost:8080/swagger-ui/index.html**

OpenAPI JSON spec: http://localhost:8080/v3/api-docs

## API Overview

| Group         | Base path          | Auth required  |
|---------------|--------------------|----------------|
| Authentication | `/api/auth`       | No             |
| Components    | `/api/components`  | No (GET)       |
| PC Builds     | `/api/builds`      | No             |
| Orders        | `/api/orders`      | Yes            |
| Validation    | `/api/validate`    | No             |
| Admin         | `/api/admin`       | ADMIN role     |

## Development

### Run tests

```bash
./gradlew test
```

### Build JAR

```bash
./gradlew build
```

### Tech stack

- **Backend**: Spring Boot 4.0.6, Spring Security (session-based), Spring Data JPA
- **Database**: PostgreSQL 16 (H2 for tests)
- **API Docs**: springdoc-openapi 3.0.3
- **Frontend**: React 19, Vite

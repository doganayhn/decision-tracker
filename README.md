# Decision Tracker

Decision Tracker is a full-stack decision journaling application that helps users log decisions, capture outcomes later, and review behavioral patterns through built-in analytics.

This repository contains:

- A Java 17 + Spring Boot backend
- JWT-based authentication
- PostgreSQL persistence with JPA
- Analytics endpoints for satisfaction, success rate, and pattern breakdowns
- A frontend served directly from Spring Boot static assets

## Screenshots

### Hero / workspace

![Hero overview](docs/screenshots/hero-overview.png)

### Analytics and decision form

![Dashboard and form](docs/screenshots/dashboard-form.png)

### Decision feed and outcome tracker

![Decision and outcome flow](docs/screenshots/decision-outcome.png)

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Security + JWT
- PostgreSQL
- Maven
- HTML, CSS, JavaScript frontend served from `src/main/resources/static`
- Docker + Docker Compose

## Project Structure

```text
src/main/java/com/decisiontracker
├── config
├── controller
├── dto
├── entity
├── exception
├── mapper
├── repository
├── security
└── service

src/main/resources
├── application.properties
└── static
    ├── index.html
    ├── styles.css
    └── app.js
```

## Features

- User registration and login with JWT authentication
- Decision creation, listing, update, and deletion
- One-outcome-per-decision tracking
- Analytics summary:
  - Average satisfaction
  - Success rate
  - Confidence to satisfaction correlation
  - Breakdown by decision type
  - Mood-based patterns
- Responsive browser UI served at `http://localhost:8080`

## Local Run

### 1. Configure database

The app reads these environment variables:

```powershell
$env:DB_URL="jdbc:postgresql://localhost:5432/decision_tracker"
$env:DB_USERNAME="postgres"
$env:DB_PASSWORD="your_password"
$env:JWT_SECRET="change-me-change-me-change-me-change-me-change-me"
```

Default values exist in `application.properties`, but they must match your real PostgreSQL setup.

### 2. Run with Maven

```powershell
mvn "-Dmaven.repo.local=.m2" test
mvn "-Dmaven.repo.local=.m2" package -DskipTests
java -jar target/decision-tracker-0.0.1-SNAPSHOT.jar
```

Then open:

- `http://localhost:8080`

## Run with Docker

```powershell
docker compose up --build
```

This starts:

- PostgreSQL on port `5432`
- Spring Boot app on port `8080`

## API Endpoints

### Auth

- `POST /api/auth/register`
- `POST /api/auth/login`

### Decisions

- `POST /api/decisions`
- `GET /api/decisions`
- `GET /api/decisions/{id}`
- `PUT /api/decisions/{id}`
- `DELETE /api/decisions/{id}`

### Outcomes

- `POST /api/outcomes`
- `GET /api/outcomes/{decisionId}`

### Analytics

- `GET /api/analytics/summary`
- `GET /api/analytics/patterns`

## Testing

```powershell
mvn "-Dmaven.repo.local=.m2" test
```

Included tests:

- Service unit tests
- Controller integration tests

## Notes

- The frontend is embedded in the Spring Boot application, so there is no separate frontend server to start.
- If `spring-boot:run` behaves inconsistently on Windows due to path encoding issues, running the packaged jar is the safer option.

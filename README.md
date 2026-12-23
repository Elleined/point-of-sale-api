# Point of Sale API

A REST API for small-business Point of Sale (POS) operations built with Java 25 and Spring Boot.

## Tech Stack
- **Java:** 25
- **Framework:** Spring Boot 4.2.0
- **Build Tool:** Gradle 9.9.4 (Groovy DSL)
- **Database:** MySQL 8 (Spring Data JPA / HikariCP)
- **Security:** Spring Security + JWT (`jjwt` 0.12.6)
- **Mapping & Boilerplate:** MapStruct 1.5.5.Final, Lombok 1.18.48
- **PDF Generation:** iText Core 8.0.5, html2pdf 5.0.5, Thymeleaf
- **Static Analysis:** Error Prone 4.4.0, NullAway 0.14.4

## Prerequisites
- JDK 25
- Docker & Docker Compose
- Git
- Note: Use the included Gradle wrapper (`./gradlew` / `.\gradlew.bat`).

## Project Structure
- `deployment/dev/.env.example` — Development environment template (copy to gitignored `deployment/dev/.env`)
- `deployment/prod/.env.example` — Production environment template (copy to gitignored `deployment/prod/.env`)
- `deployment/prod/docker-compose.yaml` — Hardened production Docker Compose stack
- `src/main/` — Application source and resources
- `src/test/` — Test suite
- `build.gradle`, `settings.gradle`, `gradle.properties` — Gradle build configuration
- `Dockerfile` — Container image definition

## Configuration & Environment Variables

| Variable | Dev Default | Prod Example | Description |
| :--- | :--- | :--- | :--- |
| `PORT` | `8090` | `8091` | HTTP server port |
| `LOG_LEVEL` | `DEBUG` | `INFO` | Application log level |
| `ALLOWED_ORIGINS` | Localhost frontend ports | `https://your-frontend.example.com` | Comma-separated CORS origins (no spaces) |
| `SPRING_OPENAPI_ENABLED` | `true` | `false` | Enables/disables OpenAPI & Swagger UI |
| `MYSQL_HOST` | `localhost` | `mysql_server` | MySQL hostname |
| `MYSQL_PORT` | `3306` | `3306` | MySQL port |
| `MYSQL_DATABASE` | `point_of_sale_api` | `point_of_sale_api` | MySQL database name |
| `MYSQL_USER` | `root` | `your_db_user` | MySQL username |
| `MYSQL_PASSWORD` | `password` | `your_db_password` | MySQL password |
| `EXPIRATION` | `86400000` | `86400000` | JWT expiration (ms) |
| `REFRESH_TOKEN_EXPIRATION` | `604800000` | `604800000` | JWT refresh token expiration (ms) |

### Docker Compose Variables (Production)

| Variable | Default | Description |
| :--- | :--- | :--- |
| `IMAGE_TAG` | `latest` | Docker image tag |
| `CONTAINER_NAME` | `point-of-sale-api` | Container name |
| `NETWORK_NAME` | `prod-point-of-sale-api-network` | Docker network name |
| `TZ` | `Asia/Manila` | Container timezone |
| `UID` / `GID` | `1000` / `1000` | Host user/group ID for non-root execution |
| `MYSQL_ROOT_PASSWORD` | *(required)* | MySQL root password |

## Setup & Running in Development Mode
1. Copy the dev env template:
   - macOS/Linux: `cp deployment/dev/.env.example deployment/dev/.env`
   - PowerShell: `Copy-Item deployment/dev/.env.example deployment/dev/.env`
2. Open the project in your IDE, configure the Run Configuration for the main Spring Boot application class to load `deployment/dev/.env`, and start it.
3. Verify the health endpoint:
   `http://localhost:8090/api/v1/point-of-sale-api/actuator/health` (expects `{"status":"UP"}`).

## Setup & Running in Production Mode (Docker)
1. Copy the prod env template:
   `cp deployment/prod/.env.example deployment/prod/.env`
2. Update `deployment/prod/.env` with real values for `ALLOWED_ORIGINS`, `MYSQL_*`, `EXPIRATION`, `REFRESH_TOKEN_EXPIRATION`, `PORT=8091`, `IMAGE_TAG=latest`, `SPRING_OPENAPI_ENABLED=false`, and `UID`/`GID` (`id -u` / `id -g`).
3. Pull and start the stack from `deployment/prod/`:
   ```bash
   docker compose pull
   docker compose up -d
   ```
4. Monitor status and logs:
   ```bash
   docker compose ps
   docker compose logs -f
   ```
5. Verify health:
   `http://localhost:8091/api/v1/point-of-sale-api/actuator/health` (expects `{"status":"UP"}`).
6. Day-2 operations:
   - Stop: `docker compose down`
   - Update: `docker compose pull && docker compose up -d`

## Access API Endpoints Easily
- Dev Swagger UI: `http://localhost:8090/api/v1/point-of-sale-api/swagger-ui/index.html`

---

## Code Quality

[![Quality Gate Status](https://sonarcloud.io/api/project_badges/quality_gate?project=Elleined_point-of-sale-api)](https://sonarcloud.io/summary/overall?id=Elleined_point-of-sale-api)
[![Reliability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_point-of-sale-api&metric=reliability_rating)](https://sonarcloud.io/summary/overall?id=Elleined_point-of-sale-api)
[![Maintainability Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_point-of-sale-api&metric=sqale_rating)](https://sonarcloud.io/summary/overall?id=Elleined_point-of-sale-api)
[![Security Rating](https://sonarcloud.io/api/project_badges/measure?project=Elleined_point-of-sale-api&metric=security_rating)](https://sonarcloud.io/summary/overall?id=Elleined_point-of-sale-api)

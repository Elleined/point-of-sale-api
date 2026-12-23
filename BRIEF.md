# BRIEF.md

## Purpose & Scope
Point of Sale (POS) REST API for small businesses built with Java 25, Spring Boot, Spring Security (JWT), Spring Data JPA (MySQL), Thymeleaf, iText PDF generation, and MapStruct.

## Core Flows & Endpoints
- Base context path: `/api/v1/point-of-sale-api`
- Manages stores, users/staff, customers, product categories, products, orders, ordered products, and PDF receipt generation.
- Exposes Actuator health and info endpoints at `/api/v1/point-of-sale-api/actuator/health`.

## Key Design Decisions
- Migrated from Maven to Gradle 9.9.4 (Groovy DSL) on Java 25 with Error Prone + NullAway.
- Zero-config dev defaults in `src/main/resources/application.properties` using `${VAR:default}` placeholders.
- Hardened production Docker Compose in `deployment/prod/docker-compose.yaml` with non-root execution, read-only filesystem, resource limits, and log rotation.

## Operations Snapshot
- **Dev port:** `8090` (`deployment/dev/.env.example`)
- **Prod port:** `8091` (`deployment/prod/.env.example`, `deployment/prod/docker-compose.yaml`)
- **Required prod vars:** `PORT`, `ALLOWED_ORIGINS`, `MYSQL_HOST`, `MYSQL_DATABASE`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, `EXPIRATION`, `REFRESH_TOKEN_EXPIRATION`

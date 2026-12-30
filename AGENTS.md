# AGENTS.md

## Stack & Commands
- **Java:** 25 (Gradle toolchain)
- **Spring Boot:** 4.2.1
- **Build tool:** Gradle 9.9.4 (Groovy DSL)
- **Build & test:** `./gradlew build --no-daemon` (`.\gradlew.bat build --no-daemon` on Windows)
- **Static analysis:** Error Prone (`4.4.0` / `error_prone_core:2.54.0`) and NullAway (`0.14.4`, JSpecify mode, currently `WARN` pending DTO/MapStruct nullability cleanup)

## Architecture & Conventions
- Base package: `com.elleined.pointofsaleapi`
- Layered/feature-oriented Spring Boot REST API with JPA entities, DTOs, MapStruct mappers, services, and REST controllers
- Context path: `/api/v1/point-of-sale-api`
- Virtual threads enabled (`spring.threads.virtual.enabled=true`)
- CORS is configured centrally via `CORSConfig` using `allowed-origins` (comma-separated, no spaces)

## Critical Invariants & Security
- Never commit `.env` or secrets. Use `deployment/dev/.env.example` and `deployment/prod/.env.example`.
- JWT signing key and expiration are driven by `JWT_SECRET` and `EXPIRATION`.
- Production Docker Compose runs non-root (`UID`/`GID`), `read_only: true`, `cap_drop: [ALL]`, and `no-new-privileges:true`.

## Testing & Skills
- Tests run with JUnit Platform (`useJUnitPlatform()`).
- Project skills live under `.agents/skills/` and `skills-lock.json`.

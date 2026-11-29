# AttendEase Backend

This is the Spring Boot REST API for AttendEase. It uses PostgreSQL to store accounts, subjects, enrollments, sessions, attendance records, and student tasks.

## Run locally

1. Install Java 21 or a compatible newer Java release and PostgreSQL 16 or newer.
2. Create a dedicated local database and login for AttendEase.
3. Copy `.env.example` to `.env.local`, then replace the database password, JWT secret, and local demo password.
4. In this folder, load the environment and start the API:

   ```bash
   set -a
   source .env.local
   set +a
   bash mvnw spring-boot:run
   ```

The API runs at `http://localhost:8080`. Check `http://localhost:8080/api/health` to see if it has started. The Angular development server uses this local API.

## Tests

With the same local environment loaded, run `bash mvnw test`. The integration tests use the configured PostgreSQL database.

`.env.local` and `application-local.properties` are for local use and are ignored by Git. This is a student mini-project and is not configured for production deployment.

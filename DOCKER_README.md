# GameFlix Backend — Docker Build & Run Guide

## Prerequisites
* **Docker Desktop** installed and running
* **Java 17** and **Maven Wrapper** (`mvnw` / `mvnw.cmd`) included in the project root
* **Postman** or `curl` for testing REST endpoints

---

## Architecture Overview
The application runs as a two-container **Docker Compose** stack connected over a private bridge network (`app-net`):
* **`mysql` (`mysql:8.0`):** Runs the `gameflix_db` database on container port `3306` (mapped to host port `3307`), persists data in a named volume (`mysql_data`), and includes a `mysqladmin ping` health check.
* **`app` (`gameflix-backend` / `eclipse-temurin:17-jre-alpine`):** Runs the packaged Spring Boot JAR on port `8080` and connects to MySQL using environment variables injected from `.env` and `compose.yaml`.

---

## Step-by-Step Build & Run Process

### 1. Configure Environment Variables
1. Copy `.env.example` to `.env` in the project root (`Gameflix/`):
   ```powershell
   Copy-Item .env.example .env
   ```
2. Verify `.env` contains your database and port settings (`MYSQL_DATABASE`, `MYSQL_ROOT_PASSWORD`, `MYSQL_USER`, `MYSQL_PASSWORD`, `MYSQL_HOST_PORT=3307`, `APP_HOST_PORT=8080`).  
   *(Note: `.env` is excluded from Git via `.gitignore`.)*

### 2. Package the Spring Boot Application
Build the executable JAR file (`target/Gameflix-0.0.1-SNAPSHOT.jar`) using Maven:
```powershell
# Windows
.\mvnw.cmd clean package -DskipTests

# macOS / Linux
./mvnw clean package -DskipTests
```

### 3. Build the Docker Image & Start the Stack
Validate the Compose file, build the Spring Boot image, and launch both containers in detached mode:
```powershell
# Validate Compose YAML syntax
docker compose config

# Build image and start MySQL + Spring Boot containers
docker compose up --build -d
```

### 4. Verify Running Containers & Logs
1. Confirm `mysql` is **`healthy`** and `app` is **`Up`**:
   ```powershell
   docker compose ps
   ```
2. Verify Spring Boot connected to MySQL and started cleanly:
   ```powershell
   docker compose logs app
   ```

### 5. Test the API & Database Persistence
1. **API Endpoint Test:** Send a `POST` request to `http://localhost:8080/api/auth/register` with a JSON payload (`username`, `email`, `password`) and confirm an HTTP `200`/`201` response.
2. **Database Verification:** Query the MySQL container to confirm Hibernate created the `users` table and persisted the record:
   ```powershell
   docker compose exec mysql mysql -uappuser -papp_classroom_pass gameflix_db -e "SHOW TABLES; SELECT * FROM users;"
   ```

---

## Stopping & Cleaning Up
* **Stop containers (keep database data):**
  ```powershell
  docker compose down
  ```
* **Stop containers and delete database volume (full reset):**
  ```powershell
  docker compose down -v
  ```

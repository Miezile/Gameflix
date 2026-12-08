# GameFlix — AI Prompt Journal & Verification Log

**Repository:** https://github.com  
**Primary AI Tool Used:** Google AI Assistant  
**Purpose:** Tracks significant prompts used during the design, implementation, testing, containerization, and security auditing of GameFlix, including human edits, debugging steps, and rationale.

---

## Module 1 & Module 3 — Architecture, Use Cases & System Design
* **Prompt Summary:** *"Generate a logical system architecture blueprint, Mermaid diagram, and endpoint breakdown for GameFlix (authentication, user management, and media/game catalog services)."*
* **AI Output:** Generated a layered Spring Boot + MySQL architecture diagram and initial REST endpoint structure.
* **What I Changed & Why:**
  * Authored the Software Requirements Specification (SRS) and 5 user stories manually to ensure acceptance criteria matched the core subscription and account management requirements rather than generic boilerplate.
  * Adapted the architecture to a modular Spring Boot monolith (`controller`, `service`, `repository`, `model`, `security`) backed by a single MySQL schema (`gameflix_db`) for cleaner local and containerized deployment.

---

## Module 4 — REST APIs, Spring Security & JWT Authentication
* **Prompt Summary:** *"Provide a Spring Boot implementation for GameFlix user registration (/api/auth/register), login (/api/auth/login), and protected profile access using Spring Security, BCrypt password hashing, and JWT Bearer tokens."*
* **AI Output:** Generated `User` entity, `UserRepository`, `AuthController`, `JwtUtil`, `JwtAuthenticationFilter`, and `SecurityConfig`.
* **What I Changed & Why:**
  * **Database Schema Generation:** Added `spring.jpa.hibernate.ddl-auto=update` in `application.properties` after initial Postman tests returned `403 Forbidden` because the `users` table did not exist yet in `gameflix_db`.
  * **HTTP Status Accuracy:** Adjusted authentication failure handling so invalid login credentials explicitly return `401 Unauthorized` instead of a generic error.
  * **Verification:** Executed 7 Postman test cases (`TC-01` through `TC-07`), verifying BCrypt password hashes in MySQL Workbench and confirming unauthorized requests without a Bearer token are rejected.

---

## Module 5 — Containerization (Dockerfile & Docker Compose)
* **Prompt Summary:** *"Create a Dockerfile and Docker Compose configuration to containerize the GameFlix Spring Boot application alongside a MySQL 8.0 database with persistent storage and health checks."*
* **AI Output:** Generated `Dockerfile` (`eclipse-temurin:17-jre-alpine`), `compose.yaml`, `.dockerignore`, and `.env.example`.
* **What I Changed & Why:**
  * **Environment & Secret Hygiene:** Moved `.env` and `target/` from `.idea/.gitignore` into the root `.gitignore` file after catching that `.idea/.gitignore` would not prevent `.env` credentials from being committed to GitHub.
  * **Port Mapping & Networking:** Mapped MySQL to host port `3307->3306` in `.env` so the containerized database would not conflict with local MySQL running on port `3306`, while keeping container-to-container traffic on `mysql:3306` over the `app-net` bridge network.
  * **Verification:** Verified container health (`docker compose ps`), startup logs (`docker compose logs app`), Postman registration (`POST /api/auth/register`), and row persistence inside the MySQL container.

---

## Module 5 — DevSecOps, GitHub Actions CI/CD, SBOM & CRA Audit
* **Prompt Summary:** *"Configure a GitHub Actions CI pipeline (.github/workflows/ci.yml) that builds the Spring Boot Maven project, builds the Docker image, generates a CycloneDX SBOM with Syft, and runs a Trivy vulnerability gate."*
* **AI Output:** Generated `.github/workflows/ci.yml` using `actions/setup-java@v4`, `anchore/sbom-action@v0`, and `aquasecurity/trivy-action@master`.
* **What I Changed & Why:**
  * **Branch Trigger & Test Flag:** Updated workflow triggers to include `master` (`branches: [ master, main ]`) and used `mvn clean package -DskipTests` on the CI runner since no live MySQL service is running during image build.
  * **UTF-8 SBOM Encoding Fix:** Replaced PowerShell's `>` redirection (which wrote UTF-16LE with a BOM and broke Trivy's JSON parser) with Syft's native `-o cyclonedx-json=/work/gameflix-sbom.cdx.json` output, generating a clean 1,362-component SBOM.
  * **Dependency Upgrade & Security Gate:** Upgraded `spring-boot-starter-parent` in `pom.xml` (`3.5.0` -> `3.5.14` -> `4.0.6`) and verified that Trivy (`exit-code: '1'`, `severity: 'CRITICAL'`) intentionally blocks builds containing unresolved CRITICAL CVEs.

---

## Module 6 — Automated Backend Testing with JUnit 5
* **Prompt Summary:** *"Generate Movie entity, MovieRepository, MovieService, and a JUnit 5 test class (MovieServiceTest) with 3 test methods validating service logic."*
* **AI Output:** Generated `Movie.java`, `MovieRepository.java`, `MovieService.java`, and `MovieServiceTest.java` using `@SpringBootTest` and `@Transactional`.
* **What I Changed & Why:**
  * **Package & Source Root Correction:** Aligned all package declarations to `com.gameflix.gameflix` to match `GameflixApplication.java`, and relocated `MovieServiceTest.java` from `src/main/java` into `src/test/java/com/gameflix/gameflix` so JUnit 5 dependencies resolved cleanly.
  * **Verification:** Confirmed local MySQL connectivity on port `3306` and executed `.\mvnw.cmd test -Dtest=MovieServiceTest`, passing all 3 unit/integration tests (`Tests run: 3, Failures: 0, Errors: 0`).

# GameFlix Backend — GitHub Actions CI Pipeline

## Workflow Overview
This repository uses **GitHub Actions** (`.github/workflows/ci.yml`) to automate continuous integration for the **GameFlix Authentication Service** (`gameflix-auth`) whenever code is pushed or a pull request is opened against the `master` or `main` branches.

## CI Pipeline Stages
Running on an `ubuntu-latest` virtual runner, the **`Spring Boot CI`** workflow executes four automated steps:

1. **Checkout Repository (`actions/checkout@v4`)**  
   Clones the latest commit from the repository onto the GitHub Actions runner.
2. **Set Up JDK 17 (`actions/setup-java@v4`)**  
   Installs and configures **Eclipse Temurin JDK 17** to match `<java.version>17</java.version>` in `pom.xml`.
3. **Build with Maven (`mvn clean package -DskipTests`)**  
   Compiles the Spring Boot application and packages the executable JAR (`target/Gameflix-0.0.1-SNAPSHOT.jar`) without requiring a live MySQL instance on the CI runner.
4. **Build Docker Image (`docker build -t gameflix-backend .`)**  
   Builds the containerized `gameflix-backend` image using the root `Dockerfile` (`eclipse-temurin:17-jre-alpine`), verifying that the packaged JAR is ready for container deployment.

## Repository Contents
- **Workflow File:** `.github/workflows/ci.yml`
- **Container Definition:** `Dockerfile`
- **Repository URL:** https://github.com/Miezile/Gameflix

# Enterprise Cloud Microservice & DevOps Automation

A production-style Java/Spring Boot microservice paired with multi-stage Docker containerization, Terraform Infrastructure as Code (IaC), and automated CI/CD via GitHub Actions.

## Architecture Overview

- **Application Layer:** Spring Boot REST microservice exposing `/api/v1/info` and `/api/v1/health` (with uptime, memory usage, active threads, and dependency status).
- **Containerization:** Multi-stage `Dockerfile` building the JAR with Maven and running it on a lightweight Alpine JRE image as a non-root user with container health checks.
- **Infrastructure as Code:** Terraform (`main.tf`) provisioning a security group and EC2 instance with automated Docker installation via `user_data`.
- **CI/CD Pipeline:** GitHub Actions (`.github/workflows/deploy.yml`) running Maven builds/tests, building and pushing Docker images to GitHub Container Registry (`ghcr.io`), and validating Terraform formatting and configuration.

## API Endpoints

- `GET /api/v1/info` — Returns service metadata (`serviceName`, `version`, `status`, `environment`, `timestamp`).
- `GET /api/v1/health` — Returns runtime health (`status`, `uptimeSeconds`, `activeThreads`, `memoryUsedMb`, `memoryMaxMb`, `dependencies`).

## Local Setup

1. Run `Application.java` from VS Code (or run `./mvnw spring-boot:run` / `mvn spring-boot:run` if Maven is installed).
2. Open:
   - `http://localhost:8080/api/v1/info`
   - `http://localhost:8080/api/v1/health`

## Docker Usage

```bash
docker build -t enterprise-microservice:latest .
docker run -d -p 8080:8080 --name enterprise-microservice enterprise-microservice:latest
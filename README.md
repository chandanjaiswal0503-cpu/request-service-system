# Service and Request Tracking System

A web application for submitting and managing service requests. It uses Spring Boot for the backend, MongoDB for persistence, Spring Security for authentication and role based access, and Thymeleaf with static HTML, CSS, and JavaScript for the interface.

## Requirements

- Java 25
- Apache Maven 3.9 or later

The project includes embedded MongoDB support for local development. No separate MongoDB service is required with the default configuration.

## Run locally

From the project directory, run:

```bash
mvn spring-boot:run
```

Then open [http://localhost:8080](http://localhost:8080).

On Windows, `run_app.bat` starts the application with the configured Java 25 installation and bundled Maven path used in the original development workspace.

## Configuration

Application settings are in `src/main/resources/application.properties`. The app listens on port `8080` by default and uses embedded MongoDB. To use another MongoDB instance, configure `spring.data.mongodb.uri` for your environment.

## Main features

- User registration, login, and profile management
- Service request creation and tracking
- Admin tools for managing users and requests
- JSON API endpoints for authentication and user/admin operations

## Build

```bash
mvn package
```

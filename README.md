# 🎤 DevCon

**A Modern Conference Management Application Built with Spring Boot 4**

DevCon is a fictional conference management application developed as a hands-on learning project for exploring the latest Spring Boot 4 features and modern Java backend technologies.

It is a rebranded and adapted version of the project built alongside Dan Vega's Spring Boot 4 crash course.

The application brings together conference management, speaker submissions, event scheduling, security, observability, and AI-powered assistance in a single application.

---

## 🔐 SpiceDB Authorization (This Branch)

This branch extends the original Spring Security implementation with **SpiceDB** for fine-grained, relationship-based access control (ReBAC).

- **Spring Security** remains responsible for authentication, login sessions, and security context management.
- **SpiceDB** handles fine-grained authorization decisions based on relationships between users and application resources.
- Authorization is modeled through relationships rather than relying exclusively on static application roles.

The original Spring Security-only implementation is preserved in the [`main` branch](../../tree/main).

---

## 🎓 Course & Inspiration

This project was originally inspired by the following resources:

- 📺 [Spring Boot 4 Crash Course — Dan Vega (YouTube)](https://www.youtube.com/watch?v=ABEEqNEGc7w&list=PL_eG8-dQucyjjM-Sf9lPhrdyKY-ifup0X&index=5)
- 💻 [Original VegaCon Repository](https://github.com/danvega/vegacon)
- 🚀 [Spring Initializr](https://start.spring.io)
- 📖 [Spring Boot Documentation](https://docs.spring.io/spring-boot)
- 🤖 [Spring AI Documentation](https://docs.spring.io/spring-ai/reference/)
- 🔐 [SpiceDB Documentation](https://authzed.com/docs)

> **Note:** This repository has been customized and rebranded as DevCon. Its implementation and behavior may differ from the original course and upstream repository.

---

## ✨ Features

DevCon combines several modern Spring ecosystem capabilities:

### 🎪 Conference Management
- Server-rendered conference pages using Spring MVC and JTE.
- Conference home page, schedule, speakers, and talk details.
- Validated Call for Papers (CFP) submission form.
- Personal dashboard for signed-in speakers to manage submissions.
- Organizer dashboard for accepting or rejecting talk proposals.

### 🔐 Security & Authorization
- Spring Security form-based authentication.
- SpiceDB-powered fine-grained, relationship-based authorization (ReBAC).
- Relationship-based access control for application resources.
- Demo users with different application roles.
- CSRF protection.
- Protected application routes and organizer tools.

### 📅 API & Integration
- Versioned conference schedule API.
- API versioning and deprecation response headers.
- GitHub HTTP Interfaces for external API integration.
- Local fake GitHub endpoint for development and testing.
- Retry mechanisms and virtual-thread-based profile refresh modes.

### 🤖 AI-Powered Assistant
- Optional **Ask DevCon** conversational assistant.
- Built with Spring AI and OpenAI.
- Answers conference-related questions using an AI-powered chat interface.

### 📊 Observability
- OpenTelemetry instrumentation.
- Local Grafana LGTM stack.
- Distributed tracing, logging, and metrics.

### 🧪 Testing
- Unit and integration tests.
- Testcontainers-backed PostgreSQL integration tests.
- Security tests covering authentication and authorization behavior.

---

## 🛠️ Technology Stack

| Category | Technologies |
|---|---|
| Language | Java 27 |
| Framework | Spring Boot 4.0 |
| Build | Gradle Kotlin DSL |
| Web | Spring MVC, JTE |
| Security & Authentication | Spring Security |
| Authorization | SpiceDB |
| Database | PostgreSQL |
| Persistence | Spring Data JDBC |
| Database Migrations | Flyway |
| AI | Spring AI, OpenAI |
| External Integration | GitHub HTTP Interfaces |
| Concurrency | Java Virtual Threads |
| Observability | OpenTelemetry, Grafana LGTM |
| Testing | JUnit, Testcontainers |
| Infrastructure | Docker, Docker Compose |

---

## 🚀 Getting Started

### 📋 Prerequisites

Make sure you have the following installed:

- ☕ JDK 27
- 🐳 Docker with Docker Compose
- 🔑 OpenAI API key (optional, required only for AI chat)

The Gradle wrapper is included, so a separate Gradle installation is not required.

### 1️⃣ Start Infrastructure

Start PostgreSQL, Grafana LGTM, and SpiceDB:

```bash
docker compose up -d postgres grafana-lgtm spicedb
```

### 2️⃣ Initialize SpiceDB

Initialize the SpiceDB schema and development relationships:

```bash
./scripts/init-spicedb.sh
```

> 💡 The local SpiceDB instance uses an in-memory datastore. Its schema and relationships are not persisted when the container is recreated, so the initialization script needs to be run again when necessary.

### 3️⃣ Run DevCon

Start the Spring Boot application:

```bash
./gradlew --no-daemon bootRun
```

The application is available at:

🌐 **http://localhost:9090**

> 💡 The application can also start Docker Compose services through Spring Boot when they are not already running. Make sure SpiceDB has been initialized before using features that require its authorization decisions.

---

## 👥 Demo Accounts

Use the following accounts to explore the different application roles:

| Role | Username | Password |
|---|---|---|
| 🛡️ Organizer | `dvega` | `dvega` |
| 🎤 Speaker | `lenak` | `lenak` |
| 🎟️ Attendee | `jordan` | `jordan` |

> ⚠️ These are in-memory demo users intended for local development and learning purposes. They are not production credentials.

---

## 🤖 Optional: Enable AI Assistant

DevCon includes an optional conversational assistant powered by Spring AI and OpenAI.

To enable the **Ask DevCon** feature, export your OpenAI API key before starting the application:

```bash
export OPENAI_API_KEY="your-api-key"
```

The application can start without this key, but AI chat responses will be unavailable.

---

## 🧪 Running Tests

Execute the complete test suite using the Gradle wrapper:

```bash
./gradlew test
```

**Testing notes:**
- Integration tests use Testcontainers with PostgreSQL.
- Docker must be available to run the integration tests.

---

## 🐳 Local Services

The following services are available during local development:

| Service | Address | Purpose |
|---|---|---|
| 🎤 DevCon | [localhost:9090](http://localhost:9090) | Conference application |
| 🐘 PostgreSQL | `localhost:5432` | Application database |
| 🔐 SpiceDB HTTP | `localhost:8443` | Authorization API |
| 🔐 SpiceDB gRPC | `localhost:50051` | Authorization API |
| 📊 Grafana LGTM | [localhost:3000](http://localhost:3000) | Observability dashboard |

---

## 📚 Learning Topics

DevCon serves as a practical playground for exploring modern Java and Spring ecosystem technologies.

The project covers:

- Spring Boot 4 starters and modular application configuration
- Docker Compose and containerized infrastructure
- Spring Data JDBC and Flyway database migrations
- Jackson 3 and JTE templating
- Spring Security authentication
- SpiceDB and Relationship-Based Access Control (ReBAC)
- SpiceDB schema and relationship modeling
- Fine-grained authorization in Spring applications
- Jakarta Bean Validation
- Testcontainers and integration testing
- Typed configuration and lazy JDBC connections
- JSpecify and NullAway
- HTTP Interfaces and retry mechanisms
- Java Virtual Threads
- API versioning and deprecation headers
- OpenTelemetry and Grafana LGTM
- Spring AI and LLM integration

---

## 🎯 Project Goals

DevCon is primarily an educational project focused on understanding how modern Spring Boot applications are designed, integrated, tested, and operated.

Rather than introducing technologies in isolation, the project combines them in a realistic application scenario.

**The goal is simple: Learn by building, experiment with modern technologies, and understand how they work together in a production-oriented architecture.**

---

⭐ If you find this project useful, feel free to explore, fork, and experiment with it!
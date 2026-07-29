<div align="center">
  <img src="images/linkforge-banner.svg" alt="LinkForge — short links and useful insights" width="100%">

  <h3>Forge memorable links. Understand every click.</h3>

  <p>
    A production-ready URL shortener delivered as one focused
    <strong>Spring Boot + Thymeleaf</strong> application.
  </p>

  <p>
    <a href="https://linkforge-mayank.onrender.com"><strong>Try the live app →</strong></a>
    &nbsp;&nbsp;·&nbsp;&nbsp;
    <a href="#run-locally-with-docker"><strong>Run locally</strong></a>
    &nbsp;&nbsp;·&nbsp;&nbsp;
    <a href="#main-routes"><strong>Explore the API</strong></a>
  </p>

  <p>
    <a href="https://openjdk.org/projects/jdk/21/"><img src="https://img.shields.io/badge/Java-21-F89820?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 21"></a>
    <a href="https://spring.io/projects/spring-boot"><img src="https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3.5"></a>
    <a href="https://www.postgresql.org/"><img src="https://img.shields.io/badge/PostgreSQL-17+-4169E1?style=for-the-badge&logo=postgresql&logoColor=white" alt="PostgreSQL"></a>
    <a href="https://www.docker.com/"><img src="https://img.shields.io/badge/Docker-ready-2496ED?style=for-the-badge&logo=docker&logoColor=white" alt="Docker ready"></a>
  </p>
</div>

> [!NOTE]
> The live demo uses Render's free tier. The first request after inactivity can
> take one or two minutes while the Spring Boot service wakes up.

## Why LinkForge?

| 🔗 Forge | 📊 Measure | 🔐 Protect | 🚀 Ship |
| --- | --- | --- | --- |
| Turn long destinations into memorable short URLs. | Track link activity from a clean personal dashboard. | JWT bearer authentication and BCrypt password hashing. | Dockerized and running with Render + Neon PostgreSQL. |

Unlike a split frontend/backend project, LinkForge keeps the complete product
in one deployable service. Spring MVC renders the Thymeleaf pages, vanilla
JavaScript drives the interactions, and the same application exposes the
secured REST API.

## Product tour

### A focused sign-in experience

![LinkForge polished sign-in page](images/login.png)

### One workspace for every link

![LinkForge polished dashboard](images/dashboard.png)

## Technology

| Area | Tools |
| --- | --- |
| Backend | Java 21, Spring Boot, Spring MVC |
| UI | Thymeleaf, HTML, CSS, vanilla JavaScript |
| Security | Spring Security, JWT, BCrypt |
| Persistence | Spring Data JPA, Hibernate, PostgreSQL |
| API documentation | Springdoc OpenAPI, Swagger UI |
| Testing | JUnit, Spring Boot Test, H2 |
| Deployment | Docker, Render, Neon |

## Architecture

```mermaid
flowchart LR
    Browser["Browser<br/>Thymeleaf + CSS + JavaScript"]
    App["Spring Boot<br/>MVC + REST API"]
    Security["Spring Security<br/>JWT filter"]
    Data["Spring Data JPA<br/>Hibernate"]
    Database[("PostgreSQL")]

    Browser --> App
    App --> Security
    Security --> Data
    Data --> Database
```

The same Spring Boot service renders the pages and exposes the REST endpoints.
After login, the browser sends the issued token as
`Authorization: Bearer <token>` when calling protected APIs.

## Run locally with Docker

Docker Compose starts LinkForge and PostgreSQL with the required development
configuration:

```bash
git clone https://github.com/mayank2OP/LinkForge.git
cd LinkForge
docker compose up --build
```

Open:

- Application: [http://localhost:8080](http://localhost:8080)
- Swagger UI: [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

Stop the containers with:

```bash
docker compose down
```

To also remove the local database volume:

```bash
docker compose down -v
```

## Run locally without Docker

### Prerequisites

- Java 21
- PostgreSQL

Create a PostgreSQL database and provide the configuration as environment
variables. The application defaults to a local database named `linkforge`.

PowerShell:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/linkforge"
$env:SPRING_DATASOURCE_USERNAME="linkforge"
$env:SPRING_DATASOURCE_PASSWORD="your-password"
$env:JWT_SECRET="replace-with-a-long-random-secret"
$env:APP_BASE_URL="http://localhost:8080"
.\mvnw.cmd spring-boot:run
```

Bash:

```bash
export SPRING_DATASOURCE_URL="jdbc:postgresql://localhost:5432/linkforge"
export SPRING_DATASOURCE_USERNAME="linkforge"
export SPRING_DATASOURCE_PASSWORD="your-password"
export JWT_SECRET="replace-with-a-long-random-secret"
export APP_BASE_URL="http://localhost:8080"
./mvnw spring-boot:run
```

## Configuration

| Variable | Required in production | Description |
| --- | --- | --- |
| `SPRING_DATASOURCE_URL` | Yes | PostgreSQL JDBC connection URL |
| `SPRING_DATASOURCE_USERNAME` | Yes | PostgreSQL role |
| `SPRING_DATASOURCE_PASSWORD` | Yes | PostgreSQL password |
| `JWT_SECRET` | Yes | Long random secret used to sign JWTs |
| `APP_BASE_URL` | Yes | Public application URL used for generated links |
| `JWT_EXPIRATION` | No | Token lifetime in milliseconds; defaults to 24 hours |
| `PORT` | No | HTTP port; defaults to `8080` |
| `SPRING_JPA_SHOW_SQL` | No | Enables SQL logging; defaults to `false` |

Never commit production credentials or secrets to the repository.

## Main routes

### Pages

| Method | Route | Description |
| --- | --- | --- |
| `GET` | `/` | Opens the sign-in page |
| `GET` | `/register` | Registration page |
| `GET` | `/dashboard` | Link management dashboard |
| `GET` | `/{shortCode}` | Redirects to the original URL |

### API

| Method | Route | Authentication | Description |
| --- | --- | --- | --- |
| `POST` | `/auth/register` | Public | Register a user |
| `POST` | `/auth/login` | Public | Authenticate and receive a JWT |
| `POST` | `/api/url/shorten` | Bearer JWT | Create a short URL |
| `GET` | `/api/url/my-urls` | Bearer JWT | List the signed-in user's URLs |
| `GET` | `/api/url/analytics/{id}` | Bearer JWT | Get analytics for a URL |

## Tests

Run the test suite with the Maven wrapper:

```bash
./mvnw test
```

On Windows:

```powershell
.\mvnw.cmd test
```

Tests use an in-memory H2 database, so a local PostgreSQL instance is not
needed.

## Production deployment

The current deployment uses:

- **Render** for the Dockerized Spring Boot web service
- **Neon** for managed PostgreSQL

Render builds the repository's `Dockerfile`. Configure the environment
variables listed above, set `APP_BASE_URL` to the Render service URL, and
deploy. Hibernate creates or updates the schema through
`spring.jpa.hibernate.ddl-auto=update`.

## Project structure

```text
src/
├── main/
│   ├── java/com/mayank/urlshortener/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── entity/
│   │   ├── exception/
│   │   ├── repository/
│   │   ├── security/
│   │   └── service/
│   └── resources/
│       ├── static/
│       │   ├── css/
│       │   └── js/
│       └── templates/
└── test/
Dockerfile
docker-compose.yml
pom.xml
```

## Author

**Mayank Rawat**

- [GitHub](https://github.com/mayank2OP)
- [LinkedIn](https://www.linkedin.com/in/mayank-rawat-540584286)

If LinkForge is useful to you, consider giving the repository a star.

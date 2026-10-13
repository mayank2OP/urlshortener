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
| Caching & limits | Redis (redirect cache, rate limits) |
| API documentation | Springdoc OpenAPI, Swagger UI |
| Testing | JUnit, Spring Boot Test, H2, Testcontainers |
| Deployment | Docker, Render, Neon |

## Architecture

```mermaid
flowchart LR
    Browser["Browser"]
    Render["Render proxy"]
    App["Spring Boot"]
    RL["Rate limit filter"]
    RC["Redirect cache<br/>Redis JSON"]
    JPA["Spring Data JPA"]
    PG[("PostgreSQL")]
    Redis[("Redis")]

    Browser --> Render --> App
    App --> RL
    RL --> RC
    RC -->|miss| JPA
    JPA --> PG
    RC --> Redis
    RL --> Redis
    App -->|async clicks| JPA
```

Public redirects (`GET /{shortCode}`) are rate-limited per client IP, resolved
through a Redis cache-aside layer, and click counts are updated asynchronously
so the hot path does not wait on PostgreSQL. API and auth routes have separate
Redis-backed limits.

### Caching strategy

- **Pattern:** cache-aside in `RedirectCache` (JSON via Jackson, not JDK serialization).
- **Positive entries:** short code → long URL + optional link expiry; TTL default **1 hour** (`app.cache.redirect-ttl`).
- **Negative entries:** unknown codes cached **60s** (`app.cache.negative-ttl`) to absorb scans.
- **Invalidation:** `evict` on delete; `putPositive` on create/update; expiry checked on read.
- **Fail-open:** Redis errors log a warning and fall back to PostgreSQL; redirects still return.

**Trade-off:** a 1h TTL can serve a stale target for up to an hour after an update unless the entry is evicted—acceptable for redirects, with explicit eviction on writes in this app.

### Rate limiting

- **Implementation:** fixed-window counters in Redis (`INCR` + TTL), shared across instances. Chosen over Bucket4j to avoid extra native deps while keeping accurate distributed counts on Render.
- **Scopes:** redirects per IP, `POST /api/url/shorten` per authenticated user, `/auth/*` per IP (stricter).
- **Headers:** `429` with `Retry-After`, `X-RateLimit-Limit`, `X-RateLimit-Remaining`.
- **Client IP:** first `X-Forwarded-For` hop when `TRUST_FORWARDED_HEADERS=true` (Render); disable if not behind a trusted proxy.
- **Fail-open:** if Redis is down, limits are skipped (configurable via `RATE_LIMIT_FAIL_OPEN`).

The same Spring Boot service renders the pages and exposes the REST endpoints.
After login, the browser sends the issued token as
`Authorization: Bearer <token>` when calling protected APIs.

## Run locally with Docker

Docker Compose starts LinkForge, PostgreSQL, and Redis with the required development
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
| `REDIS_URL` | Yes on Render | Full Redis URL from Render Key Value (`redis://` or `rediss://`) |
| `REDIS_ENABLED` | No | `true` when Key Value is linked; default `false` |
| `REDIS_HOST` | Yes (with Redis) | Redis hostname (local/Docker if not using `REDIS_URL`) |
| `REDIS_PORT` | No | Defaults to `6379` |
| `REDIS_PASSWORD` | Often on Render | Redis AUTH password |
| `REDIS_SSL` | No | Set `true` for Render Key Value / TLS |
| `REDIS_ENABLED` | No | Set `false` to disable Redis features locally |
| `CACHE_REDIRECT_TTL` | No | Positive cache TTL (e.g. `1h`) |
| `CACHE_NEGATIVE_TTL` | No | Negative cache TTL (e.g. `60s`) |
| `RATE_LIMIT_REDIRECT_PER_IP` | No | Redirects per IP per minute (default `100`) |
| `RATE_LIMIT_API_PER_USER` | No | Shorten API per user per minute (default `20`) |
| `RATE_LIMIT_AUTH_PER_IP` | No | Auth per IP per minute (default `10`) |
| `TRUST_FORWARDED_HEADERS` | No | Use `X-Forwarded-For` for rate limits (default `true`) |

Never commit production credentials or secrets to the repository.

### Live app (Render)

**URL:** [https://linkforge-mayank.onrender.com](https://linkforge-mayank.onrender.com)

After you push this branch to `main`, Render rebuilds from the `Dockerfile`. First visit after idle time may take 1–2 minutes (free tier).

### Render Redis (Key Value)

1. In [Render Dashboard](https://dashboard.render.com), open the **linkforge** web service (or create from [`render.yaml`](render.yaml)).
2. Create a **Key Value** instance (e.g. `linkforge-redis`) in the **same region** as the web service.
3. On the web service → **Environment** → **Add from Key Value** → select the instance → add **`REDIS_URL`** (connection string).
4. Set:

```text
REDIS_ENABLED=true
APP_BASE_URL=https://linkforge-mayank.onrender.com
TRUST_FORWARDED_HEADERS=true
```

(`REDIS_URL` is enough for Spring; use `rediss://` URLs as provided—no need to set `REDIS_SSL` separately.)

Keep existing Neon/Postgres and `JWT_SECRET` variables. Health check path: **`/health`**.

Without Redis, set `REDIS_ENABLED=false` so the app does not try `localhost:6379`; redirects still work (no cache/rate limits).

## Benchmarks

Scripts live under `benchmarks/`. Measured results are in [`benchmarks/RESULTS.md`](benchmarks/RESULTS.md) and `benchmarks/results/*.json`.

Local JVM workflow (no Compose required):

```powershell
redis-server --port 6379   # or Docker Redis
.\mvnw.cmd spring-boot:run -Dspring-boot.run.profiles=benchmark
.\benchmarks\seed.ps1
.\benchmarks\run-baseline.ps1 -Label after-warm
```

Use [k6](https://k6.io/) on the PATH, or set `K6_EXE`, or fall back to the `grafana/k6` Docker image via `run-baseline.ps1`.

1. **Baseline (before Redis):** run on the pre-caching commit (see `benchmarks/baseline.md`).
2. **After:** Redis enabled, seed, then cold/warm runs (`run-after.ps1 -Label after-cold` / `after-warm`).
3. Rate-limit smoke: `run-rate-limit-test.ps1` (expects low auth limit in profile or env).

Seed links: `.\benchmarks\seed.ps1 -BaseUrl http://localhost:8080`

Rate-limit smoke test: `.\benchmarks\run-rate-limit-test.ps1`

Redirect responses include `X-Cache-Status: HIT|MISS` for hit-ratio analysis in k6.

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

The default `contextLoads` test uses H2 with Redis disabled. Integration tests
under `src/test/java/.../cache` and `.../ratelimit` use **Testcontainers**
(PostgreSQL + Redis) and are skipped automatically when Docker is not available.
Run with Docker Desktop running to execute the full suite.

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

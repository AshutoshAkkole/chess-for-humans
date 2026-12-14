# Chess for Humans

A chess game-analysis coach that teaches systems and long-term plans, not just engine moves.
See `CLAUDE.md` for the product idea and the build plan.

## Layout

| Path | What |
|---|---|
| `api/` | Java 21 + Spring Boot 4.2 API: game import, jobs, reports |
| `docker-compose.yml` | Postgres 18, Redis 8.8, Kafka 4.3 (KRaft), plus the API under the `app` profile |
| `api/src/main/resources/db/migration/` | Flyway migrations |

## Run it

```bash
# Infrastructure only (run the API from your IDE against localhost)
docker compose up -d

# Everything, including the API container
docker compose --profile app up -d --build
curl localhost:8080/actuator/health      # db + redis should be UP
```

Ports: API 8080, Postgres 5432 (`chess`/`chess`), Redis 6379, Kafka 9094 from the host (`kafka:9092` inside Compose).

## Tests

Integration tests use Testcontainers (real Postgres, Redis and Kafka), so Docker must be running.

```bash
cd api && ./mvnw test        # needs a local JDK 21
```

Without a local JDK, run them in a container:

```bash
cd api && docker run --rm \
  -e TESTCONTAINERS_HOST_OVERRIDE=host.docker.internal \
  -v /var/run/docker.sock:/var/run/docker.sock \
  -v cfh-m2:/m2 -v "$PWD":/src -w /src \
  maven:3.9-eclipse-temurin-21 mvn -B -Dmaven.repo.local=/m2/repository test
```

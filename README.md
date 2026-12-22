# Task API Lab

A small Java 21 / Spring Boot REST CRUD application. We will extend this same repository in later milestones to compare WebSockets, webhooks, gRPC, Kafka and Docker-based local development.

## Prerequisites

- JDK 21
- Maven 3.9+
- Docker Engine / Docker Desktop

Verify:

```bash
java -version
mvn -version
docker --version
docker compose version
```

## Start PostgreSQL

From the repository root:

```bash
docker compose up -d postgres
docker compose ps
```

## Run the application

```bash
mvn clean package
mvn -pl task-service spring-boot:run

#Run everything (including Testcontainers): 
mvn clean install
# Skip Testcontainers (fast build): 
mvn clean install -Pskip-integration
# Skip via CLI property without a profile: 
mvn clean install -DexcludedGroups=integration
```

Application: http://localhost:8080  
Swagger UI: http://localhost:8080/swagger-ui/index.html
Prometheus: http://localhost:9090
Grafana: http://localhost:3000

## REST endpoints

- `POST /api/tasks` — create a task
- `GET /api/tasks` — list tasks
- `GET /api/tasks/{id}` — get one task
- `PATCH /api/tasks/{id}/status` — update status
- `DELETE /api/tasks/{id}` — delete a task

Example create request:

```bash
curl -i -X POST http://localhost:8080/api/tasks \
  -H 'Content-Type: application/json' \
  -d '{"title":"Learn REST vs gRPC","description":"Build the first lab","priority":"HIGH"}'
```

Example list:

```bash
curl -i http://localhost:8080/api/tasks
```

## Stop PostgreSQL

```bash
docker compose down
```

To delete the local database volume as well (destructive):

```bash
docker compose down -v
```

```bash
 docker compose logs --tail=150 task-service
```

```bash
psql -h localhost -p 15432 -U taskuser -d taskdb 
OR
docker exec -it task-postgres psql -U taskuser -d taskdb

SELECT * FROM tasks;
```

```bash
mvn -pl task-service clean test (Run integration tests)
```

```bash
docker exec -it app-redis redis-cli FLUSHALL

docker exec -it app-redis redis-cli KEYS '*'
```


## Learning milestones

1. REST CRUD + PostgreSQL + validation + Flyway
2. WebSocket live task updates
3. Webhook delivery + signature + retry
4. gRPC contract and call
5. Kafka producer/consumer + delivery trade-offs
6. Docker packaging, integration tests and observability

## Grafana Details:

```bash 
sum(rate(product_cache_requests_total[1m])) # all request
sum(rate(product_cache_misses_total[1m])) # cache rebuild rate
increase(product_cache_misses_total[5m]) # Cache loader execution (stats)


```

```bash

histogram_quantile(
  0.95,
  sum by (le) (
    rate(http_server_requests_seconds_bucket{
      uri="/api/v1/products/{id}",
      method="GET",
      status="200"
    }[5m])
  )
) * 1000
  
for i in {1..100}; do
curl -s -o /dev/null \
http://localhost:8080/api/v1/products/YOUR_PRODUCT_ID
sleep 0.2
done


```
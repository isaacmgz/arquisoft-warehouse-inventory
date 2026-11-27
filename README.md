# Warehouse Inventory API

RESTful API to manage warehouses ("sedes") and their product inventory.
Software Architecture practical exam — Team 3, Universidad de Antioquia.

## Live deployment

- API: https://inventory-api-ycnx.onrender.com/api (send `X-API-Version: 1` or `2`)
- Swagger UI: https://inventory-api-ycnx.onrender.com/swagger-ui.html
- Health: https://inventory-api-ycnx.onrender.com/actuator/health

The service runs on Render's free plan and sleeps after ~15 minutes without traffic; the first request after that takes about a minute.

## Architecture

![Deployment architecture](diagrams/architecture-deployment.png)

## Stack

| Concern | Choice |
|---|---|
| Language / framework | Java 21, Spring Boot 4.2 (Spring MVC, Data JPA, HATEOAS, Cache, Actuator) |
| Database | PostgreSQL 17 on [Neon](https://neon.tech), schema managed by Flyway |
| Cache | Redis (Render Key Value in production, `redis:7-alpine` locally) |
| API docs | OpenAPI 3 via springdoc — Swagger UI at `/swagger-ui.html` |
| Metrics | Micrometer + Prometheus endpoint at `/actuator/prometheus` |
| Containers | Docker (multi-stage `api/Dockerfile`), `docker-compose.yml` for the local stack |
| Hosting | Render (Docker web service + Key Value), Neon (database) |

## API design

- **Versioning by custom request header**: every `/api/**` request must send `X-API-Version: 1` or `X-API-Version: 2`.
  A missing or unsupported version returns `400` with a problem detail listing `supportedVersions`.
  The served version is echoed back in the `X-API-Version` response header.
- **HATEOAS**: responses use HAL (`application/hal+json`) with `self`, `warehouse`, `inventory`, `update-stock` links and paged collection links (`first`, `prev`, `next`, `last`).
- **Pagination**: `page`, `size` and `sort` query parameters on every collection.
- **Errors**: RFC 9457 problem details (`400` validation, `404` not found, `409` conflict, `422` business rule).
- **Caching**: warehouse inventory pages and single lookups are cached in Redis (TTL `CACHE_TTL`, default 10 min) and evicted on every write. If Redis is unavailable the API keeps serving from the database.

### Endpoints

| Method | Path | Versions | Description |
|---|---|---|---|
| GET | `/api` | 1+ | Entry point with links |
| GET | `/api/products?warehouseId={id}` | 1, 2 | **Inventory of a warehouse** (v2 adds a `summary`: total products, units and inventory value) |
| POST | `/api/products` | 1+ | **Register a product with its initial stock** |
| GET / PUT / DELETE | `/api/products/{id}` | 1+ | Read, update descriptive fields, delete |
| PATCH | `/api/products/{id}/stock` | 1+ | Adjust stock by a signed delta `{"quantity": n}`; never below zero (`422`) |
| GET / POST | `/api/warehouses` | 1+ | List (paged) / create warehouses |
| GET / PUT / DELETE | `/api/warehouses/{id}` | 1+ | Read, update, delete (`409` if it still has products) |

Example:

```bash
curl -H "X-API-Version: 2" "http://localhost:8080/api/products?warehouseId=1&page=0&size=5&sort=name,asc"

curl -X POST http://localhost:8080/api/products \
  -H "X-API-Version: 1" -H "Content-Type: application/json" \
  -d '{"warehouseId":1,"sku":"MED-LAP-100","name":"Laptop","description":"14-inch laptop","category":"Electronics","unitPrice":2500000,"initialStock":15}'
```

## Run locally

Requirements: Docker (or Podman) and a Neon database.

```bash
cp .env.example .env        # fill DB_URL, DB_USERNAME, DB_PASSWORD
docker compose up -d --build
```

- API: http://localhost:8080/api
- Swagger UI: http://localhost:8080/swagger-ui.html
- Health: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/prometheus

Flyway creates the schema and seed data (3 warehouses, 12 products) on first start.
Use Neon's **direct** (non-pooled) connection string for `DB_URL`, since Flyway needs a session-level connection.

### Tests

```bash
cd api
./mvnw verify                                   # all tests (H2, no external services)
./mvnw test -Dtest=ProductServiceTest           # one test class
./mvnw test -Dtest=InventoryApiIntegrationTest#methodName
```

## Deploy (Render)

`render.yaml` is a Render Blueprint that creates the Docker web service `inventory-api` and the Key Value cache `inventory-cache`.
Set `DB_URL`, `DB_USERNAME` and `DB_PASSWORD` in the Render dashboard; `REDIS_URL` is wired automatically.

## Project layout

```
api/                     Spring Boot application
  src/main/java/.../inventory/
    warehouse/           domain · application · web
    product/             domain · application · web
    shared/              config (versioning, cache, OpenAPI), error handling, root controller
  src/main/resources/db/migration/   Flyway scripts
docker-compose.yml       local stack (API + Redis)
render.yaml              Render Blueprint
diagrams/                architecture diagram
```

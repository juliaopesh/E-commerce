# Local Marketplace – Product Discovery MVP

Local Marketplace is a community-focused e-commerce prototype that helps small vendors list inventory and gives buyers simple discovery tooling. This repo contains the end-to-end demo stack for the first Product Discovery epic: a Spring Boot backend, a static frontend, and a MariaDB instance seeded with sample catalog data.

---

## At a Glance

- **Backend:** Spring Boot 3.1, Gradle, REST API for product search
- **Database:** MariaDB 11 (seeded from `data/online_retail_II.csv`)
- **Frontend:** Static HTML/CSS served by NGINX (placeholder shell)
- **Container Orchestration:** Docker Compose (`compose.yaml` for dev, `compose.deploy.yaml` for server rollout)

---

## Prerequisites

- Docker Desktop or Docker Engine 24+
- PowerShell or a POSIX shell (examples use PowerShell on Windows)

---

## Quick Start (Local Development)

```powershell
cd e-commerce
docker compose up --build
```

Services that come up:

- Frontend shell – http://localhost:3000
- Backend API – http://localhost:8080
  - Liveness probe: http://localhost:8080/health
- MariaDB – exposed on `localhost:3307` for debugging (user `local_user`, password `local_pass`; disable this host port and rotate credentials before production)

---

## Pre-Deployment Checklist

Before promoting changes to the team server, make sure to:

- **Rotate credentials** – update `compose.deploy.yaml` with secure secrets (and load them via `.env` or Docker secrets). The sample `local_root_pass` / `local_pass` values are for local dev only.
- **Restrict database access** – remove the `3307:3306` port mapping in the deployment compose file so MariaDB is only reachable inside the Docker network.

---



```powershell
docker compose logs -f backend
```

When finished: `docker compose down -v` tears everything down and clears seeded data.

---

## Running Tests

### Frontend Tests

To run frontend tests in Docker:

```powershell
docker compose --profile test run --rm frontend-test
```

This runs the tests and removes the container after completion. Coverage reports are saved to `frontend/coverage/`.

### Backend Tests

To run backend tests in Docker:

```powershell
docker compose --profile test run --rm backend-test
```

This runs the tests and removes the container after completion. Coverage reports are saved to `backend/build/reports/jacoco/test/`.

---

## Manual Test Matrix

Use the URLs below in a browser (expects JSON) or a REST client like Postman.

- `http://localhost:8080/health` – health check
- `http://localhost:8080/` – root banner
- Keyword search: `http://localhost:8080/api/products/search?keyword=mug`, `.../search?keyword=candle`, `.../search?keyword=foobar`
- Category filter: `http://localhost:8080/api/products/search?category=Home%20%26%20Kitchen`
- Combined filter: `http://localhost:8080/api/products/search?keyword=bird&category=Home%20%26%20Kitchen`
- Price and stock filters: `http://localhost:8080/api/products/search?keyword=mug&minPrice=2&maxPrice=5`, `.../search?keyword=mug&inStock=true`, `.../search?minPrice=10`
- Pagination and sorting: `http://localhost:8080/api/products/search?keyword=mug&page=1&size=10`, `.../search?keyword=mug&sort=price,DESC`, `.../search?keyword=mug&sort=name,ASC`
- Validation cases (should return HTTP 400): `http://localhost:8080/api/products/search?minPrice=30&maxPrice=10`, `.../search?size=0`

### Price Distribution Statistics

**Endpoint:** `GET /api/products/stats/distribution`

**Parameters:**
- `category` (Required): The category name to calculate distribution for (e.g., "Home & Kitchen").

**Example:**
- `http://localhost:8080/api/products/stats/distribution?category=Home%20%26%20Kitchen`

**Response:**
Returns a JSON array of 10 bins representing the price distribution.
```json
[
  { "rangeStart": 0.19, "rangeEnd": 1.77, "count": 96 },
  ...
]
```

For SQL inspection:

```powershell
docker exec -it e-commerce-mariadb-1 mariadb -ulocal_user -plocal_pass local_marketplace
SELECT COUNT(*) FROM products;
```

---

## Configuration

Backend properties are configured through environment variables (see `backend/src/main/resources/application.properties`). Keys of note:

- `DATABASE_URL` – defaults to `jdbc:mariadb://localhost:3307/local_marketplace`
- `DATABASE_USERNAME` / `DATABASE_PASSWORD`
- `PRODUCT_DATA_CSV` – path to the seed CSV (mounted via Docker Compose)
- `PRODUCT_DATA_MAX_PRODUCTS` – cap for initial import (default 4000)

Compose overrides these automatically for containers; set them manually if running the jar outside Docker.

---
On first run the backend imports the full catalog from `data/online_retail_II.csv` (one record per unique SKU). Tail the container logs to watch progress:
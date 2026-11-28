# VYPE

application

## Tech Stack

- **Backend:** Java 21, Spring Boot, Spring Security, JPA, JWT
- **Mobile:** Flutter, GetX, Dio, GetCLI
- **Database:** PostgreSQL, Redis
- **Storage:** Cloudflare R2
- **Real-time:** WebSocket, Firebase Cloud Messaging
- **Infrastructure:** Docker, Nginx

## Getting Started

Configure `.env` with your database and service credentials.

```bash
docker compose up -d --build
```

## Services

| Service | URL |
|---|---|
| API Gateway | http://localhost |
| Spring Boot | http://localhost:8080 |
| Swagger UI | http://localhost/swagger-ui.html |
| pgAdmin | http://localhost:5050 |
| PostgreSQL | localhost:5433 |
| Redis | localhost:6380 |

## Database Setup

### Import Schema

```bash
docker exec -i vype-postgres \
  psql -U vype_user -d vype_db \
  -v ON_ERROR_STOP=1 < database/schema.sql
```

### Import Indexes

```bash
docker exec -i vype-postgres \
  psql -U vype_user -d vype_db \
  -v ON_ERROR_STOP=1 < database/indexes.sql
```

### Import Demo Data

```bash
docker exec -i vype-postgres \
  psql -U vype_user -d vype_db \
  -v ON_ERROR_STOP=1 < database/seed.sql
```

> Skip schema and index imports if Docker has already initialized them.

### Database Connection

| Property | Value |
|---|---|
| Host | localhost |
| Port | 5433 |
| Database | vype_db |
| Username | vype_user |

```text
jdbc:postgresql://localhost:5433/vype_db
```

### PostgreSQL Terminal

```bash
docker exec -it vype-postgres \
  psql -U vype_user -d vype_db
```

### Verify Tables

```sql
SELECT COUNT(*) AS total_tables
FROM information_schema.tables
WHERE table_schema = 'public'
  AND table_type = 'BASE TABLE';
```

Expected result: **38 tables**.

### List Tables

```sql
\dt
```

### Exit PostgreSQL

```sql
\q
```
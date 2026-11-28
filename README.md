Import schema
docker exec -i vype-postgres \
  psql -U vype_user -d vype_db \
  -v ON_ERROR_STOP=1 < database/schema.sql

  Import indexes
docker exec -i vype-postgres \
  psql -U vype_user -d vype_db \
  -v ON_ERROR_STOP=1 < database/indexes.sql

Import demo data
docker exec -i vype-postgres \
  psql -U vype_user -d vype_db \
  -v ON_ERROR_STOP=1 < database/seed.sql

  jdbc:postgresql://localhost:5433/vype_db

Test database
Open the PostgreSQL terminal:

docker exec -it vype-postgres \
  psql -U vype_user -d vype_db

Count tables
SELECT COUNT(*) AS total_tables
FROM information_schema.tables
WHERE table_schema = 'public'
AND table_type = 'BASE TABLE';
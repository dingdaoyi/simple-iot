#!/bin/sh
# Applies doc/sql/migrations/*.sql in filename order, skipping files already recorded
# in schema_migrations. Used in two places:
#   1. postgres entrypoint on first boot (docker-entrypoint-initdb.d runs files sorted,
#      so this runs after init.sql; the migrations/ subdir itself is ignored by it)
#   2. `./deploy.sh migrate` on upgrades of an existing install
# doc/sql/migrations/ is the single source of truth - never copy new tables into init.sql.
set -e
DIR="$(cd "$(dirname "$0")" && pwd)"

q() { psql -v ON_ERROR_STOP=1 -q -U "${POSTGRES_USER:-postgres}" -d "${POSTGRES_DB:-simple}" "$@"; }

q -c "CREATE TABLE IF NOT EXISTS schema_migrations (filename text primary key, applied_at timestamptz default now())"

for f in "$DIR"/migrations/*.sql; do
    name=$(basename "$f")
    [ -n "$(q -tAc "select 1 from schema_migrations where filename='$name'")" ] && continue
    echo ">>> applying $name"
    q -f "$f"
    q -c "insert into schema_migrations(filename) values ('$name')"
done
echo ">>> schema up to date"

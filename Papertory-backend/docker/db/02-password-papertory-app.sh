#!/bin/sh
# Se ejecuta tras 01-create.sql en el primer arranque del contenedor (volumen vacío).
# create.sql crea papertory_app con una contraseña de ejemplo; aquí se sustituye por la de .env.
set -eu
psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
     -v pwd="$PAPERTORY_DB_PASSWORD" <<'EOSQL'
ALTER ROLE papertory_app PASSWORD :'pwd';
EOSQL

#!/usr/bin/env bash
# =============================================================================
# iniciar_bd_probas.sh
#
# Crea desde cero unha base de datos para probas manuais (papertory_proba):
# bórraa se xa existe, créaa baleira e aplica scripts/create.sql.
# Ao arrancar a aplicación contra ela créase o primeiro administrador
# (PAPERTORY_ADMIN_CORREO e PAPERTORY_ADMIN_CONTRASENA).
#
# Uso:
#   scripts/iniciar_bd_probas.sh [--forzar] [nome_bd]
#
#   nome_bd   Base de datos a crear (por defecto: papertory_proba).
#   --forzar  Pecha as conexións abertas á base de datos antes de borrala
#             (por exemplo, a aplicación arrancada contra ela).
#
# Conexión: usa as variables estándar de PostgreSQL. Por defecto,
# PGHOST=localhost e PGUSER=postgres (precisa poder crear e borrar bases de datos).
# =============================================================================
set -euo pipefail

export PGHOST="${PGHOST:-localhost}"
export PGUSER="${PGUSER:-postgres}"

forzar=false
bd=papertory_proba
for arg in "$@"; do
    case "$arg" in
        --forzar) forzar=true ;;
        -h|--help) sed -n '2,18p' "$0" | sed 's/^# \{0,1\}//'; exit 0 ;;
        -*) echo "Opción descoñecida: $arg" >&2; exit 2 ;;
        *) bd="$arg" ;;
    esac
done

if [[ ! "$bd" =~ ^[a-z_][a-z0-9_]*$ ]]; then
    echo "Nome de base de datos non válido: '$bd' (só minúsculas, díxitos e _)." >&2
    exit 2
fi
if [[ "$bd" == "papertory" ]]; then
    echo "Non borro 'papertory': é a base de datos principal. Usa outro nome para as probas." >&2
    exit 2
fi

dir_scripts="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
create_sql="$dir_scripts/create.sql"
[[ -f "$create_sql" ]] || { echo "Non atopo $create_sql" >&2; exit 1; }

psql_admin() { psql -X -q -v ON_ERROR_STOP=1 -d postgres "$@"; }

if ! pg_isready -q; then
    echo "PostgreSQL non responde en $PGHOST. Está arrancado?" >&2
    exit 1
fi

conexions=$(psql_admin -At -c \
    "SELECT count(*) FROM pg_stat_activity WHERE datname = '$bd' AND pid <> pg_backend_pid();")
if (( conexions > 0 )) && ! $forzar; then
    echo "Hai $conexions conexión(s) aberta(s) a '$bd' (a aplicación segue arrancada?)." >&2
    echo "Para a aplicación, ou volve executar con --forzar para pechalas." >&2
    exit 1
fi

echo "→ Borrando '$bd' se existe..."
opcion_drop=""
$forzar && opcion_drop=" WITH (FORCE)"
psql_admin -c "SET client_min_messages TO warning;" -c "DROP DATABASE IF EXISTS $bd$opcion_drop;"

echo "→ Creando '$bd'..."
psql_admin -c "CREATE DATABASE $bd;"

echo "→ Aplicando scripts/create.sql..."
psql -X -q -v ON_ERROR_STOP=1 -d "$bd" -f "$create_sql" >/dev/null

taboas=$(psql -X -At -d "$bd" -c \
    "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_type = 'BASE TABLE';")
echo "✓ Base de datos '$bd' lista ($taboas táboas, sen datos)."
echo
echo "Arranca a aplicación contra ela, desde a carpeta do backend (Papertory-backend/):"
echo
echo "  PAPERTORY_DB_URL=jdbc:postgresql://$PGHOST:${PGPORT:-5432}/$bd \\"
echo "  PAPERTORY_ADMIN_CORREO=admin@proba.local \\"
echo "  PAPERTORY_ADMIN_CONTRASENA=admin-proba-123 \\"
echo "  JAVA_HOME=/usr/lib/jvm/java-21-openjdk mvn spring-boot:run"

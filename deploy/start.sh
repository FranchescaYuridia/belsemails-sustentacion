#!/bin/sh
set -eu

if [ -z "${DATABASE_URL:-}" ]; then
  echo "Falta DATABASE_URL."
  exit 1
fi

# Render entrega postgres://usuario:clave@host/base
rest="${DATABASE_URL#*://}"
credentials="${rest%%@*}"
hostpart="${rest#*@}"
export DB_USERNAME="${credentials%%:*}"
export DB_PASSWORD="${credentials#*:}"
hostport="${hostpart%%/*}"
export PGDATABASE="${hostpart#*/}"
PGDATABASE="${PGDATABASE%%\?*}"
export PGDATABASE
export PGHOST="${hostport%%:*}"
export PGPORT="${hostport##*:}"
if [ "$PGPORT" = "$PGHOST" ]; then
  export PGPORT=5432
fi
export PGUSER="$DB_USERNAME"
export PGPASSWORD="$DB_PASSWORD"
export PGSSLMODE=require

export DB_URL="jdbc:postgresql://${PGHOST}:${PGPORT}/${PGDATABASE}?sslmode=require"
export PORT="${PORT:-10000}"
export SPRING_PROFILES_ACTIVE=demo
export COOKIE_SECURE=true
export MAIL_ENABLED=true
export MAIL_FROM="${MAIL_FROM:-marketing@belse.demo.test}"
export MAIL_LIMIT="${MAIL_LIMIT:-2}"
export MAIL_WINDOW="${MAIL_WINDOW:-PT20S}"
export SMTP_HOST=127.0.0.1
export SMTP_PORT=1025
export SMTP_AUTH=false
export SMTP_STARTTLS=false
export SMTP_SSL=false

if [ -n "${RENDER_EXTERNAL_URL:-}" ]; then
  export CORS_ALLOWED_ORIGINS="$RENDER_EXTERNAL_URL"
  export MAIL_PUBLIC_API_URL="${RENDER_EXTERNAL_URL}/api/v1"
fi

if [ -z "${JWT_SECRET:-}" ]; then
  echo "Falta JWT_SECRET."
  exit 1
fi

echo "Esperando PostgreSQL..."
i=0
until pg_isready -h "$PGHOST" -p "$PGPORT" -U "$PGUSER" >/dev/null 2>&1; do
  i=$((i + 1))
  if [ "$i" -gt 40 ]; then
    echo "PostgreSQL no respondió."
    exit 1
  fi
  sleep 2
done

tables="$(psql -tAc "select count(*) from information_schema.tables where table_schema='public' and table_name='belse_user'")"
if [ "$tables" = "0" ]; then
  echo "Creando tablas y datos de demostración..."
  for file in 00_schema.sql 01_client_permissions.sql 02_sessions.sql 03_delivery.sql 03b_segmentation.sql 03c_role_matrix.sql 03d_user_status.sql 04_demo.sql; do
    psql -v ON_ERROR_STOP=1 -f "/opt/belse/db/$file"
  done
fi

export MP_WEBROOT=/bandeja/
export MP_UI_BIND_ADDR=127.0.0.1:8025
export MP_SMTP_BIND_ADDR=unix:/tmp/mailpit-smtp.sock:666
mailpit >/tmp/mailpit.log 2>&1 &

i=0
until [ -S /tmp/mailpit-smtp.sock ]; do
  i=$((i + 1))
  if [ "$i" -gt 30 ]; then
    echo "Mailpit no abrió el socket SMTP."
    cat /tmp/mailpit.log
    exit 1
  fi
  sleep 1
done

python3 /app/smtp_guard.py >/tmp/smtp-guard.log 2>&1 &

# Render exige un puerto abierto enseguida. El panel puede servirse mientras arranca Java.
envsubst '${PORT}' < /etc/nginx/nginx.conf.template > /etc/nginx/nginx.conf
nginx -g 'daemon off;' &
nginx_pid=$!

java -jar /app/app.jar >/tmp/backend.log 2>&1 &
backend_pid=$!
tail -n +1 -F /tmp/backend.log &

i=0
until grep -q "Started MailingBackendApplication" /tmp/backend.log || curl -sS -o /dev/null -w "%{http_code}" "http://127.0.0.1:8080/api/v1/auth/login" | grep -Eq '^[0-9]{3}$'; do
  if ! kill -0 "$backend_pid" 2>/dev/null; then
    echo "El backend se detuvo al arrancar."
    cat /tmp/backend.log
    exit 1
  fi
  if ! kill -0 "$nginx_pid" 2>/dev/null; then
    echo "Nginx se detuvo al arrancar."
    exit 1
  fi
  i=$((i + 1))
  if [ "$i" -gt 180 ]; then
    echo "El backend no arrancó a tiempo."
    cat /tmp/backend.log
    exit 1
  fi
  sleep 2
done

echo "Backend listo."
wait "$nginx_pid"

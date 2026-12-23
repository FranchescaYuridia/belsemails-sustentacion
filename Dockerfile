FROM node:22-alpine AS frontend
WORKDIR /frontend
COPY frontend/package.json frontend/package-lock.json ./
RUN npm ci --no-audit --no-fund
COPY frontend/ ./
ENV VITE_API_BASE_URL=/api/v1
RUN npm run build

FROM maven:3.9.11-eclipse-temurin-21 AS backend
WORKDIR /backend
COPY backend/pom.xml ./
COPY backend/src ./src
RUN mvn -B -DskipTests package

FROM axllent/mailpit:v1.27 AS mailpit

FROM eclipse-temurin:21-jre-jammy
RUN apt-get update \
    && apt-get install -y --no-install-recommends nginx postgresql-client gettext-base ca-certificates curl python3 \
    && rm -rf /var/lib/apt/lists/*
COPY --from=mailpit /mailpit /usr/local/bin/mailpit
COPY --from=backend /backend/target/mailing-backend-0.0.1-SNAPSHOT.jar /app/app.jar
COPY --from=frontend /frontend/dist /usr/share/nginx/html
COPY backend/db /opt/belse/db
COPY demo/04_demo.sql /opt/belse/db/04_demo.sql
COPY deploy/nginx.conf.template /etc/nginx/nginx.conf.template
COPY deploy/start.sh /app/start.sh
COPY deploy/smtp_guard.py /app/smtp_guard.py
RUN chmod +x /app/start.sh /usr/local/bin/mailpit /app/smtp_guard.py
ENV JAVA_TOOL_OPTIONS="-XX:MaxRAMPercentage=60.0 -XX:+UseSerialGC"
EXPOSE 10000
CMD ["/app/start.sh"]

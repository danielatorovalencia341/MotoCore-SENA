FROM node:22-bookworm-slim AS frontend
WORKDIR /app
COPY frontend/package.json ./
RUN npm install --no-audit --no-fund
COPY frontend/ ./
RUN npm run build

FROM maven:3.9-eclipse-temurin-17 AS backend
WORKDIR /app
COPY backend/pom.xml ./
COPY backend/src ./src
COPY --from=frontend /app/dist/ ./src/main/resources/static/
RUN mvn -B verify

FROM eclipse-temurin:17-jre
WORKDIR /app
COPY --from=backend /app/target/motocore-api-1.0.0.jar ./app.jar
RUN groupadd --system motocore && useradd --system --gid motocore motocore
USER motocore
ENV PORT=10000
EXPOSE 10000
ENTRYPOINT ["java","-Xmx256m","-XX:MaxMetaspaceSize=128m","-jar","/app/app.jar"]

# ── Stage 1: build React frontend ──────────────────────────────
FROM node:20-alpine AS frontend
WORKDIR /workspace/frontend
COPY frontend/package*.json ./
RUN npm ci --prefer-offline
COPY frontend/ ./
RUN npm run build
# Vite outDir: ../src/main/resources/static  →  /workspace/src/main/resources/static

# ── Stage 2: build Spring Boot JAR ─────────────────────────────
FROM eclipse-temurin:17-jdk-alpine AS backend
WORKDIR /workspace

# Gradle wrapper + build files first (layer cache for deps)
COPY gradlew settings.gradle build.gradle ./
COPY gradle/ gradle/
RUN chmod +x gradlew
RUN ./gradlew dependencies --no-daemon --console=plain -q || true

# Source code
COPY src/ src/

# Inject fresh frontend build (overwrites anything in static/)
COPY --from=frontend /workspace/src/main/resources/static src/main/resources/static

RUN ./gradlew bootJar -x test --no-daemon --console=plain

# ── Stage 3: minimal runtime image ─────────────────────────────
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=backend /workspace/build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]

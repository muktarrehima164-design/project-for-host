# ==============================================================
#  EthioCareer - Dockerfile (used by Render)
#  Stage 1 builds the jar with Maven, stage 2 runs it on a small JRE.
# ==============================================================

# ---------- Stage 1: build ----------
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /build

# Copy only pom.xml first so the dependency download is cached between builds
COPY pom.xml .
RUN mvn -B dependency:go-offline

COPY src ./src
# Tests are run in GitHub (mvn test); skip them here to keep the deploy fast
RUN mvn -B -DskipTests package

# ---------- Stage 2: run ----------
FROM eclipse-temurin:17-jre
WORKDIR /app

COPY --from=build /build/target/*.jar /app/app.jar

# Folder where CVs are saved (see UPLOAD_DIR in render.yaml)
RUN mkdir -p /app/uploads/cvs

# Memory settings for a small (512 MB) instance. Override with the JAVA_OPTS env var.
ENV JAVA_OPTS="-XX:MaxRAMPercentage=60 -XX:+UseSerialGC -XX:TieredStopAtLevel=1 -Xss512k"

# The app listens on $PORT (Render sets it; defaults to 8080 locally)
EXPOSE 8080
ENTRYPOINT ["sh", "-c", "exec java $JAVA_OPTS -jar /app/app.jar"]

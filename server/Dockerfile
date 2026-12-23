FROM maven:3-eclipse-temurin-27 AS build
WORKDIR /workspace

COPY pom.xml mvnw ./
COPY .mvn .mvn
RUN mvn -B -ntp dependency:go-offline

COPY src ./src
RUN mvn -B -DskipTests package

FROM eclipse-temurin:25-jre
LABEL authors="4bderrahmane"

RUN useradd -m springuser || true
USER springuser
WORKDIR /home/springuser

ARG JAR_FILE=/workspace/target/backend-*.jar
COPY --from=build ${JAR_FILE} ./app.jar

EXPOSE 8080

# Bash's /dev/tcp because the JRE image ships neither curl nor wget. The endpoint shares the
# per-IP auth rate limit, so keep the interval well below it.
HEALTHCHECK --interval=30s --timeout=5s --start-period=60s --start-interval=10s --retries=3 \
    CMD ["bash", "-c", "exec 3<>/dev/tcp/127.0.0.1/8080 && printf 'GET /actuator/health HTTP/1.0\\r\\nHost: localhost\\r\\n\\r\\n' >&3 && head -n 1 <&3 | grep -q ' 200'"]

ENTRYPOINT ["java", "-jar", "./app.jar"]

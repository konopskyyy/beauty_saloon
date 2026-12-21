# Production image: build once into a JAR, run on a small JRE runtime.
FROM gradle:8.12-jdk21 AS builder
WORKDIR /workspace
COPY app/settings.gradle app/build.gradle ./
COPY app/src/ src/
RUN gradle bootJar --no-daemon

FROM eclipse-temurin:21-jre AS runtime
WORKDIR /app
RUN groupadd -r app && useradd -r -g app app
COPY --from=builder /workspace/build/libs/*.jar app.jar
USER app
EXPOSE 8080
ARG SPRING_PROFILE=prod
ENV SPRING_PROFILE=${SPRING_PROFILE}
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

# syntax=docker/dockerfile:1

# ---- Build: compile, run the unit tests, package the jar ----
  FROM eclipse-temurin:25-jdk AS build
  WORKDIR /workspace

  # Dependencies first: this layer is reused until pom.xml changes.
  COPY .mvn/ .mvn/
  COPY mvnw pom.xml ./
  RUN --mount=type=cache,target=/root/.m2 ./mvnw -B -q dependency:go-offline

  COPY lombok.config ./
  COPY src/ src/
  # package runs the unit tests; a failing test fails the image build.
  RUN --mount=type=cache,target=/root/.m2 ./mvnw -B package \
      && cp target/card-spend-api-*.jar application.jar \
      && java -Djarmode=tools -jar application.jar extract --layers --destination extracted

  # ---- Run: JRE only, non-root ----
  FROM eclipse-temurin:25-jre
  RUN groupadd --system --gid 10001 app \
      && useradd --system --uid 10001 --gid app --no-create-home app \
      && mkdir -p /app/logs \
      && chown app:app /app/logs
  WORKDIR /app

  # Layers from least to most often changed, so a code change only rebuilds the last one.
  COPY --from=build /workspace/extracted/dependencies/ ./
  COPY --from=build /workspace/extracted/spring-boot-loader/ ./
  COPY --from=build /workspace/extracted/snapshot-dependencies/ ./
  COPY --from=build /workspace/extracted/application/ ./

  USER app
  EXPOSE 8080
  ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "application.jar"]

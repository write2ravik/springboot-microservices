# ---------- Stage 1: build the jar ----------
FROM docker.io/library/eclipse-temurin:21-jdk AS build
WORKDIR /workspace

# Copy only the build files first, so dependencies are cached as their own layer
COPY .mvn/ .mvn/
COPY mvnw pom.xml ./
RUN sed -i 's/\r$//' mvnw && chmod +x mvnw && ./mvnw -q dependency:go-offline

# Now the source code (changes often, so it comes last)
COPY src/ src/
RUN ./mvnw -q package -DskipTests

# ---------- Stage 2: the image we actually run ----------
FROM docker.io/library/eclipse-temurin:21-jre
WORKDIR /app
RUN useradd --system --uid 1001 appuser
COPY --from=build /workspace/target/*.jar app.jar
USER appuser
EXPOSE 8082
ENTRYPOINT ["java", "-XX:MaxRAMPercentage=75", "-jar", "app.jar"]
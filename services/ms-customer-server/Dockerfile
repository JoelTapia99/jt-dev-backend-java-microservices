# ==============================
# BUILD STAGE
# ==============================

FROM eclipse-temurin:21-jdk AS builder

WORKDIR /workspace

COPY . .

RUN chmod +x mvnw && \
    ./mvnw -pl :ms-customer-server -am clean package -DskipTests

# ==============================
# RUNTIME STAGE
# ==============================

FROM eclipse-temurin:21-jre

WORKDIR /app

COPY --from=builder \
    /workspace/services/ms-customer-server/target/*.jar \
    app.jar

USER 10001

EXPOSE 8090

ENTRYPOINT ["java", "-jar", "app.jar"]
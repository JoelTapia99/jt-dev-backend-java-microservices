# syntax=docker/dockerfile:1

FROM eclipse-temurin:21-jdk AS builder

ARG MODULE_NAME
ARG MODULE_PATH

WORKDIR /workspace

COPY . .

RUN sed -i 's/\r$//' mvnw && chmod +x mvnw

RUN --mount=type=cache,target=/root/.m2 \
        ./mvnw -B -ntp -pl ":${MODULE_NAME}" -am clean package -DskipTests

RUN cp "${MODULE_PATH}"/target/*.jar /workspace/app.jar

FROM eclipse-temurin:21-jre AS runtime

WORKDIR /app

COPY --from=builder /workspace/app.jar app.jar

USER 10001

ENTRYPOINT ["java", "-jar", "app.jar"]
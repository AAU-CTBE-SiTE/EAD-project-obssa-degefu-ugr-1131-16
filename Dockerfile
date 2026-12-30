FROM maven:3.9.9-eclipse-temurin-21 AS builder
WORKDIR /build
ARG MODULE
COPY pom.xml .
COPY common ./common
COPY services ./services
COPY infrastructure ./infrastructure
RUN mvn -pl ${MODULE} -am -DskipTests package \
    && cp ${MODULE}/target/*-SNAPSHOT.jar /build/app.jar

FROM eclipse-temurin:21-jre-alpine
RUN apk add --no-cache wget \
    && addgroup -S appgroup \
    && adduser -S appuser -G appgroup
WORKDIR /app
COPY --from=builder /build/app.jar app.jar
RUN chown -R appuser:appgroup /app
USER appuser
ENTRYPOINT ["java", "-jar", "/app/app.jar"]

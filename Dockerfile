# Etapa 1: compilación con Maven
FROM maven:3.9-eclipse-temurin-17-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn -B clean package -DskipTests

# Etapa 2: imagen de ejecución con JRE 17
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
RUN addgroup -S taskflow && adduser -S taskflow -G taskflow
COPY --from=build /app/target/*.jar app.jar
USER taskflow

EXPOSE 8081

# Memoria limitada para el plan gratuito de Render (512 MB)
ENTRYPOINT ["java", "-Xmx384m", "-jar", "app.jar"]

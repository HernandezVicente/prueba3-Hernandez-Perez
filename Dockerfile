# Etapa 1: Compilación con Maven y JDK 21
FROM maven:3.9-eclipse-temurin-21 AS builder
WORKDIR /app

# Copia pom.xml y descarga dependencias primero para aprovechar la caché de capas
COPY pom.xml .
RUN mvn dependency:go-offline -B

# Copia el código fuente y empaqueta el JAR
COPY src ./src
RUN mvn clean package -DskipTests

# Etapa 2: Imagen final ligera con JRE 21 y usuario no root
FROM eclipse-temurin:21-jre
WORKDIR /app

ENV APP_ENV=production
EXPOSE 3001

# Crea grupo y usuario no root
RUN groupadd -r appgroup && useradd -r -g appgroup appuser

# Copia únicamente el JAR generado desde la etapa de compilación
COPY --from=builder /app/target/*.jar app.jar

# Ajusta permisos y cambia al usuario no root
RUN chown -R appuser:appgroup /app
USER appuser

ENTRYPOINT ["java", "-jar", "/app/app.jar"]
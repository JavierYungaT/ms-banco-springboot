# Etapa 1: Build con Gradle
FROM eclipse-temurin:21-jdk-alpine AS builder

WORKDIR /app

# Copiar archivos de configuración de Gradle primero
# (aprovecha el caché de Docker si no cambiaron)
COPY gradlew .
COPY gradle gradle
COPY build.gradle .
COPY settings.gradle .

# Dar permisos de ejecución al wrapper
RUN chmod +x ./gradlew

# Descargar dependencias (cacheadas si build.gradle no cambia)
RUN ./gradlew dependencies --no-daemon

# Copiar el código fuente
COPY src src

# Compilar y generar el JAR (sin tests, se corren aparte)
RUN ./gradlew bootJar --no-daemon -x test

# ──────────────────────────────────────────────────────────────
# Etapa 2: Imagen final liviana solo con JRE
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

# Copiar solo el JAR desde la etapa de build
COPY --from=builder /app/build/libs/*.jar app.jar

# Puerto que expone el microservicio
EXPOSE 8081

# Comando de arranque
ENTRYPOINT ["java", "-jar", "app.jar"]
# Banco Microservicios API

Prueba técnica - Arquitectura de Microservicios con Java Spring Boot

## Tecnologías
- Java 21
- Spring Boot 3.2.3
- PostgreSQL
- RabbitMQ
- Docker + Docker Compose
- Gradle

## Arquitectura
2 microservicios independientes:
- **ms-clientes** (puerto 8081): Gestión de personas y clientes
- **ms-cuentas** (puerto 8082): Gestión de cuentas, movimientos y reportes

Comunicación asincrónica mediante RabbitMQ (patrón Publisher/Subscriber)

## Cómo levantar el proyecto

### Requisitos
- Docker Desktop instalado y corriendo
- Java 21

### Pasos
1. Clonar el repositorio
   git clone https://github.com/JavierYungaT/ms-banco-springboot

2. Entrar a la carpeta
   cd banco-microservicios-api

3. Levantar todos los servicios
   docker-compose up --build

4. Verificar que todo está corriendo
   docker-compose ps

### URLs disponibles
| Servicio      | URL                          |
|---------------|------------------------------|
| ms-clientes   | http://localhost:8081/api    |
| ms-cuentas    | http://localhost:8082/api    |
| RabbitMQ UI   | http://localhost:15672       |

### Credenciales RabbitMQ
- Usuario: guest
- Contraseña: guest

## Endpoints principales

### ms-clientes (8081)
- POST   /api/clientes
- GET    /api/clientes
- GET    /api/clientes/{id}
- PUT    /api/clientes/{id}
- DELETE /api/clientes/{id}

### ms-cuentas (8082)
- POST   /api/cuentas
- GET    /api/cuentas
- PUT    /api/cuentas/{id}
- DELETE /api/cuentas/{id}
- POST   /api/movimientos
- GET    /api/movimientos
- GET    /api/reportes?clienteId=1&fechaInicio=2026-05-25T00:00:00&fechaFin=2026-05-31T23:59:59

## Probar con Postman
Importar el archivo:
BancoMicroservicios.postman_collection.json

## Pruebas
- 6 pruebas unitarias (ClienteServiceImplTest)
- 4 pruebas unitarias (MovimientoServiceImplTest)
- 5 pruebas de integración (ClienteControllerIntegrationTest)

Para correr las pruebas desde IntelliJ:
Click derecho sobre la clase de test → Run

# API Gateway

API Gateway for routing, authentication, and cross-cutting concerns.

## Tech Stack

- **Spring Boot**: 3.2.2
- **Spring Cloud**: 2023.0.0
- **Java**: 17
- **Spring Cloud Gateway**: Reactive routing
- **JWT**: Authentication
- **Redis**: Rate limiting
- **Resilience4j**: Circuit breaker

## Clean Architecture & Clean Code

This project follows **Clean Architecture** and **Clean Code** principles:

### Clean Code Principles Applied

1. **Meaningful Names**: Variables, methods, and classes have descriptive names
2. **Single Responsibility**: Each class/method does one thing well
3. **Small Functions**: Methods are short and focused
4. **DRY (Don't Repeat Yourself)**: No code duplication
5. **Error Handling**: Proper exception handling with logging
6. **Comments**: Code is self-documenting with minimal comments

### SOLID Principles

- **S**ingle Responsibility Principle
- **O**pen/Closed Principle
- **L**iskov Substitution Principle
- **I**nterface Segregation Principle
- **D**ependency Inversion Principle

## Running the Application

```bash
# Build
./mvnw clean package

# Run
./mvnw spring-boot:run

# Run with Docker
docker build -t api-gateway .
docker run -p 8080:8080 api-gateway
```

## Configuration

Environment variables:
- `EUREKA_SERVER`: Eureka server URL
- `REDIS_HOST`: Redis host
- `REDIS_PORT`: Redis port
- `JWT_SECRET`: JWT secret key

## Author

Brayan Aguilar - 2026
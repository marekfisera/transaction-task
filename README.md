# Transaction Task Application

A Spring Boot 3.5.4 application built with Java 21 for managing transactions with full CRUD support, filtering, sorting, pagination, and validation.

## Features

- Create, read, update, and delete transactions
- Filter by actor, type, and creation date
- Sort by any field in ascending/descending order
- Pagination support
- Ingest transactions from external systems
- Validation and error handling
- Fully documented code and clean architecture
- Test coverage for all critical logic

## Tech Stack

- Java 21
- Spring Boot 3.5.4
- Spring Data JPA
- MySQL
- Hibernate
- Liquibase
- MapStruct
- JUnit + MockMvc

## Getting Started

### Prerequisites

- JDK 21
- MySQL 8+
- Maven

## API Documentation (Swagger UI)

This application includes interactive API documentation via Swagger UI, powered by [springdoc-openapi](https://springdoc.org/).

Once the application is running, you can access it at:

http://localhost:8080/swagger-ui/index.html

### Database Setup

Update `src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/transactions_db
spring.datasource.username=your_user
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=none
spring.liquibase.enabled=true
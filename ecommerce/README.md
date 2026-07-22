# E-commerce Backend API

A RESTful e-commerce backend built with Java and Spring Boot.

## Features

- User registration and login
- BCrypt password encryption
- JWT authentication
- CUSTOMER and ADMIN roles
- Category CRUD
- Product CRUD and search
- Shopping cart management
- Order creation
- Inventory reduction after checkout
- Order status management

## Technologies

- Java
- Spring Boot
- Spring Security
- JWT
- Spring Data JPA
- PostgreSQL
- Maven

## Requirements

- Java 17 or later
- PostgreSQL
- Maven

## Environment Variables

```text
DB_URL=jdbc:postgresql://localhost:5432/ecommerce_db
DB_USERNAME=postgres
DB_PASSWORD=your_password
JWT_SECRET=your_long_secret_key
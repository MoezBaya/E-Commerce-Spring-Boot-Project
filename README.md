# E-Commerce Spring Boot Project

A robust and scalable E-commerce backend built with Spring Boot, featuring JWT authentication, role-based access control, file uploads, and virus scanning.

## 🚀 Features

- **User Authentication**: Secure Login/Signup using JWT (JSON Web Tokens).
- **Role-Based Access Control**: Different permissions for ADMIN, SELLER, and USER.
- **Product Management**: Full CRUD operations for products with category support.
- **Cart Management**: Add, update, and remove products from the shopping cart.
- **Order Processing**: Complete checkout flow with address management and order tracking.
- **Security**: 
  - JWT stored in HttpOnly cookies (optional) or Authorization headers.
  - Password encryption using BCrypt.
  - XSS protection via JSoup sanitization.
  - **Virus Scanning**: Integrated ClamAV for scanning uploaded product images.
- **Performance**: Caching with Spring Cache.
- **Mapping**: Optimized object mapping using MapStruct.

## 🛠 Tech Stack

- **Java 17**
- **Spring Boot 3.x**
- **Spring Security** (JWT)
- **Spring Data JPA** (PostgreSQL / H2)
- **MapStruct** & **ModelMapper**
- **Lombok**
- **ClamAV** (Antivirus integration)
- **Maven** (Dependency management)

## 📋 Prerequisites

- **JDK 17+**
- **Maven**
- **Docker** (Optional, for running ClamAV)
- **PostgreSQL** (Or H2 for quick testing)

## ⚙️ Configuration

1. **Database**: Update `src/main/resources/application.properties` with your database credentials.
   ```properties
   spring.datasource.url=jdbc:postgresql://localhost:5432/ecom
   spring.datasource.username=your_username
   spring.datasource.password=your_password
   ```

2. **Antivirus (ClamAV)**:
   - Ensure a ClamAV instance is running. You can use the provided `docker-compose.yml`:
     ```bash
     docker-compose up -d
     ```
   - Configuration in `application.properties`:
     ```properties
     clamav.enabled=true
     clamav.host=localhost
     clamav.port=3310
     ```

## 🏃 Running the Application

```bash
mvn clean install
mvn spring-boot:run
```

The application will be available at `http://localhost:8081`.

## 📚 API Documentation

Once started, you can access the Swagger UI:
`http://localhost:8081/swagger-ui/index.html`

## 📁 Project Structure

- `src/main/java/com/example/ecom/config`: Security and App configurations.
- `src/main/java/com/example/ecom/controller`: REST Endpoints.
- `src/main/java/com/example/ecom/model`: JPA Entities.
- `src/main/java/com/example/ecom/service`: Business logic implementation.
- `src/main/java/com/example/ecom/repositories`: Data access layers.
- `src/main/java/com/example/ecom/payload`: DTOs and Responses.
- `src/main/java/com/example/ecom/mapper`: MapStruct mappers.

## 📄 License

This project is licensed under the MIT License.

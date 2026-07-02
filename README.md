MechanicFinderPro
=================

Find trusted mechanics near you — instantly.

---

## 📋 Overview

**MechanicFinderPro** is a production-ready Spring Boot application that connects vehicle owners with trusted local mechanics. Users can search, book, review, and manage mechanic services through a modern web interface and REST API.

---

## 🚀 Features

- 🔍 **Search Mechanics** – by location, specialty, rating
- 📅 **Book Appointments** – real-time slot selection
- ⭐ **Reviews & Ratings** – rate and review mechanics
- 👤 **User Profiles** – manage your bookings and history
- 🔐 **JWT Authentication** – secure login with role-based access
- 📱 **Responsive UI** – glassmorphism design, works on all devices
- 📊 **Dashboard** – for mechanics to manage their services
- 📧 **Email Notifications** – booking confirmations (extensible)
- 🐳 **Docker Support** – containers for app + database

---

## 🛠 Tech Stack

| Layer       | Technology                                    |
|-------------|-----------------------------------------------|
| Backend     | Java 21, Spring Boot 3.2.5                    |
| Security    | Spring Security, JWT (jjwt 0.12.5)            |
| Database    | MySQL 8, JPA / Hibernate, Flyway              |
| API Docs    | Swagger / OpenAPI (springdoc 2.5.0)           |
| Frontend    | Thymeleaf, HTML5, CSS3 (Glassmorphism), JS    |
| Build       | Maven, Java 21                                |
| Container   | Docker, Docker Compose                        |
| Monitoring  | Spring Actuator                               |

---

## 📁 Project Structure

```
MechanicFinderPro/
├── pom.xml
├── README.md
├── .gitignore
├── Dockerfile
├── docker-compose.yml
├── src/main/java/com/mechanicfinder/
│   ├── MechanicFinderProApplication.java
│   ├── config/
│   │   ├── SwaggerConfig.java
│   │   ├── SecurityConfig.java
│   │   └── CorsConfig.java
│   ├── controller/
│   │   ├── AuthController.java
│   │   ├── MechanicController.java
│   │   ├── BookingController.java
│   │   ├── ReviewController.java
│   │   └── PageController.java
│   ├── service/
│   │   ├── UserService.java
│   │   ├── MechanicService.java
│   │   ├── BookingService.java
│   │   └── ReviewService.java
│   ├── repository/
│   │   ├── UserRepository.java
│   │   ├── MechanicRepository.java
│   │   ├── BookingRepository.java
│   │   └── ReviewRepository.java
│   ├── entity/
│   │   ├── User.java
│   │   ├── Mechanic.java
│   │   ├── Booking.java
│   │   ├── Review.java
│   │   └── Role.java
│   ├── dto/
│   │   ├── UserDto.java
│   │   ├── MechanicDto.java
│   │   ├── BookingDto.java
│   │   ├── ReviewDto.java
│   │   ├── LoginRequest.java
│   │   └── RegisterRequest.java
│   ├── exception/
│   │   ├── GlobalExceptionHandler.java
│   │   ├── ResourceNotFoundException.java
│   │   ├── BadRequestException.java
│   │   └── UnauthorizedException.java
│   ├── security/
│   │   ├── JwtTokenProvider.java
│   │   ├── JwtAuthenticationFilter.java
│   │   ├── CustomUserDetailsService.java
│   │   └── SecurityConstants.java
│   └── util/
│       ├── AppConstants.java
│       ├── DateUtils.java
│       └── ValidationUtils.java
├── src/main/resources/
│   ├── application.properties
│   ├── application-dev.properties
│   ├── application-prod.properties
│   ├── logback-spring.xml
│   ├── static/css/style.css
│   ├── static/js/app.js
│   └── templates/index.html
├── database/schema.sql
├── postman/MechanicFinderPro.postman_collection.json
└── scripts/run.sh
```

---

## 🔧 Prerequisites

- Java 21+
- Maven 3.9+
- MySQL 8.0+
- Docker & Docker Compose (optional)

---

## 🏃‍♂️ How to Run

### Option 1: Local Development

```bash
# 1. Create MySQL database
mysql -u root -p -e "CREATE DATABASE mechanicfinder;"

# 2. Clone the project and navigate
cd MechanicFinderPro

# 3. Build the project
mvn clean install -DskipTests

# 4. Run
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# 5. Access
#    App:  http://localhost:8080
#    API Docs: http://localhost:8080/swagger-ui.html
#    H2 Console (dev): http://localhost:8080/h2-console
```

### Option 2: Docker Compose (Recommended)

```bash
# Build and run everything
docker-compose up --build

# Access
#    App:  http://localhost:8080
#    API Docs: http://localhost:8080/swagger-ui.html
```

### Option 3: Production JAR

```bash
mvn clean package -DskipTests
java -jar target/MechanicFinderPro-1.0.0.jar --spring.profiles.active=prod
```

---

## 🔐 Default Credentials

After running the schema.sql or Flyway migration:

| Role     | Email                  | Password |
|----------|------------------------|----------|
| Admin    | admin@mechanicfinder.com | admin123 |
| User     | user@mechanicfinder.com  | user123  |
| Mechanic | mechanic@mechanicfinder.com | mech123 |

---

## 📡 API Endpoints

### Authentication
| Method | Endpoint          | Description        |
|--------|-------------------|--------------------|
| POST   | /api/auth/login   | Login, get JWT     |
| POST   | /api/auth/register| Register new user  |

### Mechanics
| Method | Endpoint                  | Description                 |
|--------|---------------------------|-----------------------------|
| GET    | /api/mechanics            | List all mechanics          |
| GET    | /api/mechanics/{id}       | Get mechanic by ID          |
| GET    | /api/mechanics/search     | Search by location/specialty|
| POST   | /api/mechanics            | Add mechanic (ADMIN)        |
| PUT    | /api/mechanics/{id}       | Update mechanic             |
| DELETE | /api/mechanics/{id}       | Delete mechanic (ADMIN)     |

### Bookings
| Method | Endpoint                  | Description            |
|--------|---------------------------|------------------------|
| GET    | /api/bookings             | List user bookings     |
| POST   | /api/bookings             | Create booking         |
| PUT    | /api/bookings/{id}/status | Update booking status  |
| DELETE | /api/bookings/{id}        | Cancel booking         |

### Reviews
| Method | Endpoint                       | Description               |
|--------|--------------------------------|---------------------------|
| GET    | /api/mechanics/{id}/reviews    | Get reviews for mechanic  |
| POST   | /api/mechanics/{id}/reviews    | Add review                |

---

## 🐳 Docker Details

```yaml
Services:
  - app: Spring Boot (port 8080)
  - db:  MySQL 8 (port 3306)
```

Environment variables for Docker:
- `MYSQL_ROOT_PASSWORD` – root password
- `MYSQL_DATABASE` – database name
- `SPRING_PROFILES_ACTIVE` – active profile

---

## 🧪 Testing

```bash
mvn test                          # unit tests
mvn verify                        # integration tests
mvn test -Dtest=MechanicServiceTests # specific test
```

---

## 📊 API Documentation (Swagger)

Once running:
```
http://localhost:8080/swagger-ui.html
http://localhost:8080/v3/api-docs
```

---

## 🛡️ Security Features

- **Password Hashing**: BCrypt (Spring Security)
- **JWT Tokens**: Signed with HMAC-SHA256, 24h expiry
- **Role-Based Access**: USER, MECHANIC, ADMIN
- **Input Validation**: Jakarta Validation annotations
- **SQL Injection**: Prevented via JPA Prepared Statements
- **CORS**: Configurable allowed origins
- **CSRF**: Disabled for REST API (token-based), enabled for web forms

---

## 📈 Performance Optimizations

- Connection pooling (HikariCP)
- Pagination for list endpoints
- Database indexes on foreign keys
- Lazy loading for JPA associations
- Response caching (ETag support)
- Structured logging (Logback)

---

## 🤝 Contributing

1. Fork the repository
2. Create your feature branch (`git checkout -b feature/amazing`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push (`git push origin feature/amazing`)
5. Open a Pull Request

---

## 📄 License

MIT License – Free to use, modify, and distribute.

---

## 👨‍💻 Author

**Java_Babu** – Senior Software Architect & Java Expert

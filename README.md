# 🔗 URL Shortener

A Spring Boot application that converts long URLs into short links.

## 🚀 Features

- URL shortening (Base62 encoding)
- Custom short codes
- Expiration dates
- Click tracking
- RESTful API

## 🛠️ Tech Stack

- **Backend:** Java 21, Spring Boot 3.5
- **Database:** PostgreSQL 15
- **Testing:** JUnit 5, Mockito
- **Build:** Maven

## 📦 Setup

### 1. Clone the Repository
```bash
git clone https://github.com/YOUR_USERNAME/url-shortener.git
cd url-shortener
```

### 2. Start PostgreSQL
```bash
docker run -d \
  --name postgres \
  -e POSTGRES_USER=postgres \
  -e POSTGRES_PASSWORD=postgres \
  -e POSTGRES_DB=urlshortener \
  -p 5432:5432 \
  postgres:15
```

### 3. Run the Application
```bash
./mvnw spring-boot:run
```

The application will start at `http://localhost:8080`

## 📚 API Usage

### Shorten URL
```bash
POST http://localhost:8080/api/urls

{
  "originalUrl": "https://github.com/username/project",
  "expiresInDays": 30
}
```

**Response:**
```json
{
  "shortCode": "aB3xY9k",
  "shortUrl": "http://localhost:8080/aB3xY9k",
  "originalUrl": "https://github.com/username/project"
}
```

### Redirect

Visit `http://localhost:8080/aB3xY9k` in your browser → Automatically redirects!

### Get URL Details
```bash
GET http://localhost:8080/api/urls/aB3xY9k
```

**Response:**
```json
{
  "shortCode": "aB3xY9k",
  "originalUrl": "https://github.com/username/project",
  "clickCount": 5,
  "createdAt": "2025-11-05T15:30:00"
}
```

## 🧪 Testing
```bash
./mvnw test
```

## 📁 Project Structure
```
src/
├── main/java/com/urlshortener/
│   ├── controller/      # REST API
│   ├── service/         # Business logic
│   ├── repository/      # Database access
│   ├── entity/          # Data models
│   ├── dto/             # Request/Response objects
│   └── exception/       # Error handling
└── test/                # Tests
```

## 🔧 Configuration

**application.properties:**
```properties
server.port=8080
spring.datasource.url=jdbc:postgresql://localhost:5432/urlshortener
spring.datasource.username=postgres
spring.datasource.password=postgres
```

## 🎯 Future Ideas

- [ ] QR code generation
- [ ] Analytics dashboard
- [ ] Rate limiting
- [ ] Custom domain support
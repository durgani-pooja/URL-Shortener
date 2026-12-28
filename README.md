# LinkFlow | Scalable URL Shortener

**A Full-Stack URL Management System Built for Performance, Reliability, and Scalability**

LinkFlow is a full-stack URL shortening application developed using Java, Spring Boot, React, MySQL, and Redis. It provides URL generation, custom aliases, high-speed redirection, click analytics, expiration management, and request throttling through a modular backend architecture.

The application incorporates backend engineering concepts such as caching, database optimization, idempotent API operations, request validation, and containerized deployment.

## Key Capabilities

- **URL Generation:** Converts long URLs into compact, unique short links.
- **Custom Aliases:** Supports user-defined short URL identifiers.
- **HTTP Redirection:** Redirects users using HTTP 302 responses.
- **Click Analytics:** Tracks and retrieves URL access statistics.
- **URL Lifecycle Management:** Supports updating, deleting, and expiration of URLs.
- **Redis Caching:** Reduces repeated database lookups through cached URL mappings.
- **Rate Limiting:** Controls excessive incoming requests using Bucket4j.
- **Idempotent Requests:** Uses idempotency keys to support safe repeated creation requests.
- **Paginated APIs:** Implements pagination for analytics retrieval.
- **Centralized Exception Handling:** Provides consistent application-level error handling.
- **Containerized Deployment:** Packages application services using Docker and Docker Compose.

## Technology Stack

| Component | Technology |
|---|---|
| Programming Language | Java |
| Backend Framework | Spring Boot |
| Frontend | React, JavaScript, CSS |
| Database | MySQL 8 |
| Caching | Redis |
| Persistence | Spring Data JPA, Hibernate |
| Rate Limiting | Bucket4j |
| Build Tool | Maven |
| Containerization | Docker, Docker Compose |
| Web Server | Nginx |
| Version Control | Git, GitHub |

## System Architecture

```text
                   CLIENT
                     |
                     v
               REACT FRONTEND
                     |
                     v
                  NGINX
                     |
                     v
             SPRING BOOT API
                     |
          +----------+----------+
          |                     |
          v                     v
        REDIS                 MYSQL
       CACHE                 DATABASE
          |                     |
          +----------+----------+
                     |
                     v
             URL REDIRECTION
               & ANALYTICS
```

### Architecture Highlights

**1. Layered Backend Architecture**

Separates controllers, services, repositories, entities, and configuration to improve maintainability and separation of concerns.

**2. Caching Strategy**

Uses Redis to cache frequently accessed URL mappings, reducing database access during URL resolution.

**3. Data Persistence**

Uses MySQL with Spring Data JPA and Hibernate for persistent URL storage and analytics.

**4. Request Protection**

Implements request throttling using Bucket4j to control excessive API requests.

**5. Data Consistency**

Uses atomic database updates for click counts and cache invalidation when URL records change.

## Core Functional Modules

| Module | Responsibilities |
|---|---|
| URL Management | URL creation, custom aliases, update and deletion |
| Redirection | Resolve short codes and redirect to original URLs |
| Analytics | Track clicks and retrieve URL statistics |
| Caching | Cache URL mappings and manage cache expiration |
| Rate Limiting | Restrict excessive incoming requests |
| Exception Handling | Handle validation, missing URLs, and expired links |

## REST API Reference

**Base URL:** `http://localhost:8081`

| HTTP Method | Endpoint | Function |
|---|---|---|
| POST | `/api/urls/shorten` | Generate a short URL |
| POST | `/api/urls/custom` | Create a custom short URL |
| GET | `/{shortCode}` | Redirect to original URL |
| GET | `/api/analytics` | Retrieve URL analytics |
| GET | `/api/analytics/{shortCode}` | Retrieve analytics for a URL |
| PUT | `/api/urls/{shortCode}` | Update a URL |
| DELETE | `/api/urls/{shortCode}` | Delete a URL |

### API Request Example

**Create Short URL**

```http
POST /api/urls/shorten
Content-Type: application/json
Idempotency-Key: unique-request-123
```

```json
{
  "originalUrl": "https://www.amazon.com"
}
```

**Example Response**

```json
{
  "originalUrl": "https://www.amazon.com",
  "shortCode": "abc1234"
}
```

*Illustrative response; the actual response structure and generated code depend on the implementation.*

### URL Redirection

```http
GET /abc1234
```

The backend resolves the short code and returns an HTTP 302 response with the original URL in the `Location` header.

### Analytics Retrieval

```http
GET /api/analytics?page=0&size=5
```

Retrieves URL analytics using pagination.

## Project Structure

```text
URL-Shortener/
│
├── frontend/
│   ├── src/
│   ├── public/
│   ├── Dockerfile
│   ├── nginx.conf
│   └── package.json
│
├── url-shortener/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/urlshortener/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── entity/
│   │   │   │   ├── exception/
│   │   │   │   ├── repository/
│   │   │   │   └── service/
│   │   │   └── resources/
│   │   └── test/
│   ├── Dockerfile
│   └── pom.xml
│
├── postman/
├── docker-compose.yml
├── .gitignore
└── README.md
```

## Local Setup and Execution

### Prerequisites

- Java version compatible with the Maven project.
- Node.js 22.
- Docker Desktop.
- Git.

### 1. Clone the Repository

```bash
git clone https://github.com/durgani-pooja/URL-Shortener.git
cd URL-Shortener
```

### 2. Configure Environment Variables

Create a `.env` file in the root directory:

```env
DB_PASSWORD=your_mysql_password
```

Keep credentials outside version control.

### 3. Build and Run

```bash
docker compose up --build
```

Docker Compose starts the frontend, backend, MySQL, and Redis services.

### 4. Access the Application

| Service | Address |
|---|---|
| Frontend | http://localhost:3000 |
| Backend | http://localhost:8081 |

### 5. Stop Services

```bash
docker compose down
```

To remove persistent database and Redis volumes:

```bash
docker compose down -v
```

**Note:** The second command permanently removes the associated container volumes and their stored data.

## Testing and Validation

Backend unit tests are included for service-level functionality.

Execute tests using:

```powershell
cd url-shortener
.\mvnw.cmd test
```

Key validation scenarios include:

- Short URL generation and custom aliases.
- URL redirection and HTTP response handling.
- Click-count tracking.
- Analytics retrieval and pagination.
- Invalid URL validation.
- Expired URL handling.
- URL update and deletion.
- Request rate limiting.

## Engineering Principles Demonstrated

- Object-oriented programming and modular design.
- RESTful API development.
- Database persistence and transaction management.
- Redis-based caching and cache invalidation.
- HTTP protocols and redirection.
- Idempotent API operations.
- Input validation and exception handling.
- Rate limiting and request control.
- Containerization and service orchestration.
- Unit testing and backend validation.

## Future Enhancements

- Distributed rate limiting with Redis.
- Authentication and user-specific URL management.
- Advanced analytics and reporting.
- QR code generation.
- Custom domain integration.
- Integration and load testing.
- Centralized monitoring and logging.
- Production deployment with managed infrastructure.

## Author

**Durgani Pooja**

B.Tech | Computer Science and Data Science

[GitHub Profile](https://github.com/durgani-pooja) · [Project Repository](https://github.com/durgani-pooja/URL-Shortener)

---

*Developed as a software engineering project to demonstrate full-stack development, backend architecture, API engineering, caching, and scalable application design.*

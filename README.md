# URL Shortener - Backend

Spring Boot REST API for URL shortening service.

## Tech Stack

- Java 17
- Spring Boot 3.x
- PostgreSQL
- JWT Authentication
- Docker

## Live demo
See this project live at: urlshortener.antoniopmartinho.pt

## Environment Variables

Create a `.env` file or set these environment variables:

```env
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/urlshortener
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=your_password

# JWT
JWT_SECRET=your-secret-key-min-512-bits
JWT_EXPIRATION=86400000

# CORS
CORS_ALLOWED_ORIGINS=http://localhost:4200,https://your-frontend-domain.com

# Server
SERVER_PORT=8080
```

## Local Development

### Prerequisites
- Java 17+
- Maven 3.6+
- PostgreSQL 14+

### Run Locally

```bash
# Install dependencies
mvn clean install

# Run application
mvn spring-boot:run
```

### Run with Docker

```bash
# Build image
docker build -t url-shortener-backend .

# Run container
docker run -p 8080:8080 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://host.docker.internal:5432/urlshortener \
  -e SPRING_DATASOURCE_USERNAME=postgres \
  -e SPRING_DATASOURCE_PASSWORD=postgres \
  -e JWT_SECRET=your-secret-key \
  url-shortener-backend
```

## Deploy to Dokploy

### 1. Create PostgreSQL Database in Dokploy
- Go to Dokploy dashboard
- Create a new PostgreSQL service
- Note the connection details

### 2. Deploy Backend
- Create a new application in Dokploy
- Connect your Git repository
- Set build settings:
  - Build Type: Dockerfile
  - Dockerfile Path: `Dockerfile`
  - Port: 8080

### 3. Environment Variables
Add these in Dokploy:
```
SPRING_DATASOURCE_URL=jdbc:postgresql://postgres-service:5432/urlshortener
SPRING_DATASOURCE_USERNAME=postgres
SPRING_DATASOURCE_PASSWORD=<your-db-password>
JWT_SECRET=<generate-secure-key-512-bits>
JWT_EXPIRATION=86400000
CORS_ALLOWED_ORIGINS=https://your-frontend-domain.com
SERVER_PORT=8080
```

### 4. Health Check
- Path: `/actuator/health`
- Port: 8080

## API Endpoints

### Authentication
- `POST /api/auth/register` - Register new user
- `POST /api/auth/login` - Login user

### URLs
- `POST /api/urls` - Create short URL (authenticated)
- `GET /api/urls` - Get user's URLs (authenticated)
- `GET /api/urls/{id}` - Get URL details (authenticated)
- `DELETE /api/urls/{id}` - Delete URL (authenticated)
- `GET /{shortCode}` - Redirect to original URL (public)

## Production Considerations

1. **JWT Secret**: Generate a secure 512-bit key
   ```bash
   openssl rand -base64 64
   ```

2. **Database**: Use managed PostgreSQL service

3. **CORS**: Update `CORS_ALLOWED_ORIGINS` with your frontend domain

4. **Logging**: Logs are written to stdout (captured by Docker)

5. **Health Checks**: Available at `/actuator/health`

## License

MIT

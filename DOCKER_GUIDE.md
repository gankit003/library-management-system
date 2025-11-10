# Docker Guide - Library Management System 🐳

## 📋 Table of Contents
1. [Prerequisites](#prerequisites)
2. [Quick Start](#quick-start)
3. [Docker Commands](#docker-commands)
4. [Environment Variables](#environment-variables)
5. [Troubleshooting](#troubleshooting)

---

## 🎯 Prerequisites

### Install Docker:
- **Mac**: [Docker Desktop for Mac](https://docs.docker.com/desktop/install/mac-install/)
- **Windows**: [Docker Desktop for Windows](https://docs.docker.com/desktop/install/windows-install/)
- **Linux**: [Docker Engine](https://docs.docker.com/engine/install/)

### Verify Installation:
```bash
docker --version
# Should show: Docker version 20.x.x or higher

docker-compose --version
# Should show: Docker Compose version v2.x.x or higher
```

---

## 🚀 Quick Start

### Option 1: Using Docker Compose (Recommended)

```bash
# 1. Build and start the application
docker-compose up --build

# 2. Application will be available at:
# http://localhost:8080

# 3. Test the API
curl http://localhost:8080/api/books

# 4. Stop the application
docker-compose down
```

### Option 2: Using Docker Commands

```bash
# 1. Build the Docker image
docker build -t library-management:latest .

# 2. Run the container
docker run -d \
  -p 8080:8080 \
  --name library-app \
  library-management:latest

# 3. Check if running
docker ps

# 4. View logs
docker logs library-app

# 5. Stop the container
docker stop library-app

# 6. Remove the container
docker rm library-app
```

---

## 🐳 Docker Commands Reference

### Build Commands

```bash
# Build image with default name
docker build -t library-management .

# Build with specific tag
docker build -t library-management:v1.0.0 .

# Build without cache (force rebuild)
docker build --no-cache -t library-management .

# Build using docker-compose
docker-compose build

# Build and start
docker-compose up --build
```

### Run Commands

```bash
# Run in detached mode (background)
docker run -d -p 8080:8080 --name library-app library-management

# Run with environment variables
docker run -d \
  -p 8080:8080 \
  -e LIBRARY_NAME="My Library" \
  -e LIBRARY_MAX_BOOKS_PER_USER=10 \
  --name library-app \
  library-management

# Run with interactive terminal (for debugging)
docker run -it -p 8080:8080 library-management

# Run docker-compose in background
docker-compose up -d

# Run docker-compose in foreground (see logs)
docker-compose up
```

### Management Commands

```bash
# List running containers
docker ps

# List all containers (including stopped)
docker ps -a

# View container logs
docker logs library-app

# Follow logs in real-time
docker logs -f library-app

# View last 100 lines of logs
docker logs --tail 100 library-app

# Execute command inside running container
docker exec -it library-app sh

# Stop container
docker stop library-app

# Start stopped container
docker start library-app

# Restart container
docker restart library-app

# Remove container
docker rm library-app

# Remove container forcefully
docker rm -f library-app
```

### Docker Compose Commands

```bash
# Start services
docker-compose up

# Start in background
docker-compose up -d

# Stop services
docker-compose down

# Stop and remove volumes
docker-compose down -v

# View logs
docker-compose logs

# Follow logs
docker-compose logs -f

# View logs for specific service
docker-compose logs library-app

# Restart services
docker-compose restart

# View running services
docker-compose ps

# Execute command in service
docker-compose exec library-app sh
```

### Image Management

```bash
# List images
docker images

# Remove image
docker rmi library-management

# Remove unused images
docker image prune

# Remove all unused images
docker image prune -a

# Tag image
docker tag library-management:latest library-management:v1.0.0
```

### Cleanup Commands

```bash
# Remove all stopped containers
docker container prune

# Remove all unused images
docker image prune -a

# Remove all unused volumes
docker volume prune

# Remove everything unused (containers, images, networks, volumes)
docker system prune -a --volumes

# View disk usage
docker system df
```

---

## 🔧 Environment Variables

### Override Configuration

You can override `application.properties` values using environment variables in Docker:

#### In docker-compose.yml:
```yaml
environment:
  - LIBRARY_NAME=My Custom Library
  - LIBRARY_MAX_BOOKS_PER_USER=10
  - LIBRARY_LOAN_DURATION_DAYS=21
  - FEATURE_EMAIL_NOTIFICATIONS=false
```

#### In docker run command:
```bash
docker run -d \
  -p 8080:8080 \
  -e LIBRARY_NAME="My Custom Library" \
  -e LIBRARY_MAX_BOOKS_PER_USER=10 \
  -e LIBRARY_LOAN_DURATION_DAYS=21 \
  -e FEATURE_EMAIL_NOTIFICATIONS=false \
  --name library-app \
  library-management
```

### Environment Variable Naming Convention

Spring Boot automatically maps environment variables to properties:

| application.properties | Environment Variable |
|------------------------|---------------------|
| `library.name` | `LIBRARY_NAME` |
| `library.max-books-per-user` | `LIBRARY_MAX_BOOKS_PER_USER` |
| `feature.email-notifications` | `FEATURE_EMAIL_NOTIFICATIONS` |
| `spring.datasource.url` | `SPRING_DATASOURCE_URL` |

**Rule**: Replace `.` with `_` and use UPPERCASE

---

## 🧪 Testing the Dockerized Application

### 1. Health Check
```bash
# Check if application is healthy
curl http://localhost:8080/api/books

# Or using docker exec
docker exec library-app wget --no-verbose --tries=1 --spider http://localhost:8080/api/books
```

### 2. Test with Postman

Import the Postman collection and test as usual:
- Base URL: `http://localhost:8080`
- All endpoints work the same way

### 3. View Application Logs
```bash
# Real-time logs
docker logs -f library-app

# Last 50 lines
docker logs --tail 50 library-app

# Logs with timestamps
docker logs -t library-app
```

### 4. Access Container Shell
```bash
# Access container shell
docker exec -it library-app sh

# Inside container, you can:
# - Check Java version: java -version
# - View environment: env | grep LIBRARY
# - Check running processes: ps aux
```

---

## 🔍 Troubleshooting

### Issue 1: Port Already in Use
```
Error: Bind for 0.0.0.0:8080 failed: port is already allocated
```

**Solution**:
```bash
# Stop the process using port 8080
# On Mac/Linux:
lsof -ti:8080 | xargs kill -9

# Or use different port in docker-compose.yml:
ports:
  - "8081:8080"  # Access on http://localhost:8081
```

### Issue 2: Build Fails
```
Error: Failed to execute goal
```

**Solution**:
```bash
# Clean and rebuild
docker-compose down
docker-compose build --no-cache
docker-compose up
```

### Issue 3: Container Exits Immediately
```bash
# Check logs to see why
docker logs library-app

# Common causes:
# - Application failed to start
# - Port conflict
# - Missing dependencies
```

### Issue 4: Can't Connect to Application
```bash
# Check if container is running
docker ps

# Check if port is mapped correctly
docker port library-app

# Check container logs
docker logs library-app

# Test from inside container
docker exec library-app wget --spider http://localhost:8080/api/books
```

### Issue 5: Out of Disk Space
```bash
# Clean up unused Docker resources
docker system prune -a --volumes

# Check disk usage
docker system df
```

---

## 📊 Docker Architecture

### Multi-Stage Build

Our Dockerfile uses 2 stages:

```
Stage 1 (Build):
- Base: Maven + JDK 17
- Purpose: Compile Java code
- Output: JAR file

Stage 2 (Runtime):
- Base: JRE 17 (smaller)
- Purpose: Run application
- Size: ~200MB (vs 800MB with full JDK)
```

### Benefits:
- ✅ Smaller final image
- ✅ Faster startup
- ✅ More secure (no build tools in production)

---

## 🎯 Production Considerations

### 1. Use Environment-Specific Configurations

```yaml
# docker-compose.prod.yml
services:
  library-app:
    environment:
      - SPRING_PROFILES_ACTIVE=prod
      - LOGGING_LEVEL_ROOT=WARN
```

### 2. Use External Database

Uncomment PostgreSQL section in `docker-compose.yml`:
```yaml
services:
  library-app:
    depends_on:
      - postgres
    environment:
      - SPRING_DATASOURCE_URL=jdbc:postgresql://postgres:5432/librarydb

  postgres:
    image: postgres:15-alpine
    # ... rest of config
```

### 3. Add Volume for Data Persistence

```yaml
services:
  library-app:
    volumes:
      - app-data:/app/data
volumes:
  app-data:
```

### 4. Set Resource Limits

```yaml
services:
  library-app:
    deploy:
      resources:
        limits:
          cpus: '1'
          memory: 512M
        reservations:
          cpus: '0.5'
          memory: 256M
```

---

## 📝 Common Workflows

### Development Workflow
```bash
# 1. Make code changes
# 2. Rebuild and restart
docker-compose up --build

# Or with separate commands:
docker-compose build
docker-compose up
```

### Production Deployment
```bash
# 1. Build with production tag
docker build -t library-management:1.0.0 .

# 2. Tag for registry
docker tag library-management:1.0.0 yourregistry/library-management:1.0.0

# 3. Push to registry
docker push yourregistry/library-management:1.0.0

# 4. Deploy on server
docker pull yourregistry/library-management:1.0.0
docker run -d -p 8080:8080 yourregistry/library-management:1.0.0
```

### Quick Rebuild
```bash
# Rebuild only changed layers
docker-compose build

# Force complete rebuild
docker-compose build --no-cache
```

---

## 🎓 Best Practices

### ✅ DO:
- Use multi-stage builds
- Run as non-root user
- Set resource limits
- Use health checks
- Keep images small
- Use specific version tags

### ❌ DON'T:
- Run as root in production
- Store secrets in Dockerfile
- Use `latest` tag in production
- Include unnecessary files
- Ignore `.dockerignore`

---

## 📚 Additional Resources

- [Docker Documentation](https://docs.docker.com/)
- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Spring Boot with Docker](https://spring.io/guides/gs/spring-boot-docker/)
- [Docker Best Practices](https://docs.docker.com/develop/dev-best-practices/)

---

## 🚀 Quick Reference

```bash
# Start everything
docker-compose up -d

# View logs
docker-compose logs -f

# Stop everything
docker-compose down

# Restart
docker-compose restart

# Clean everything
docker-compose down -v
docker system prune -a
```

---

**Your application is now Dockerized! 🐳**

Access it at: `http://localhost:8080`


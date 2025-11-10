# Library Management System

A comprehensive Spring Boot REST API for managing a library system with role-based access control using Spring Security.

## 📋 Features

- **User Authentication & Authorization** with Spring Security (HTTP Basic Auth)
- **Role-Based Access Control** (ADMIN, LIBRARIAN, USER)
- **Complete CRUD Operations** for Books, Authors, Categories, and Users
- **Book Loan Management** with issue/return tracking
- **Overdue Detection** and fine calculation
- **Advanced Search** capabilities
- **H2 In-Memory Database** for easy setup and testing
- **RESTful API Design** with proper HTTP status codes
- **Global Exception Handling**
- **Input Validation**

## 🏗️ Technology Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Security** (HTTP Basic Authentication)
- **Spring Data JPA**
- **H2 Database** (In-Memory)
- **Lombok** (Reduce boilerplate)
- **Maven** (Build tool)

## 📊 Database Schema

### Entity Relationships

```
USER (1) ────────── (*) BOOK_LOAN (*) ────────── (1) BOOK
  │                                                   │
  └─────────────── (created_by)                      │
                                                      │
                            (1) AUTHOR (1) ───────────┤
                            (1) CATEGORY (1) ─────────┘
```

### Tables

- **users**: User accounts with roles
- **books**: Book inventory
- **authors**: Book authors
- **categories**: Book categories
- **book_loans**: Loan transactions

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker & Docker Compose (optional, for containerized deployment)

### Installation & Running

#### Option 1: Using Maven (Traditional)

1. **Clone or extract the project**
   ```bash
   cd library-management
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Application will start on** `http://localhost:8080`

#### Option 2: Using Docker 🐳 (Recommended)

1. **Make sure Docker is installed and running**

2. **Build and start with Docker Compose**
   ```bash
   # Build and start
   docker-compose up --build
   
   # Or run in background
   docker-compose up -d
   
   # Stop
   docker-compose down
   ```

3. **Application will be available at** `http://localhost:8080`

**📖 See [DOCKER_GUIDE.md](DOCKER_GUIDE.md) for complete Docker documentation**

### Access Points

- **API Base URL**: `http://localhost:8080/api`
- **H2 Console**: `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:librarydb`
  - Username: `admin`
  - Password: `admin`

## 👥 Test User Credentials

The application comes pre-loaded with test users:

| Username   | Password  | Role      | Permissions                                    |
|------------|-----------|-----------|------------------------------------------------|
| admin      | admin123  | ADMIN     | Full access to all resources                   |
| librarian  | lib123    | LIBRARIAN | Manage books, authors, issue/return books      |
| john       | user123   | USER      | Read-only access to books, authors, categories |

## 🔐 Role-Based Access Control

### Permission Matrix

| Operation              | ADMIN | LIBRARIAN | USER |
|------------------------|-------|-----------|------|
| View Books             | ✅    | ✅        | ✅   |
| Create/Update Book     | ✅    | ✅        | ❌   |
| Delete Book            | ✅    | ❌        | ❌   |
| View Authors           | ✅    | ✅        | ✅   |
| Create/Update Author   | ✅    | ✅        | ❌   |
| Delete Author          | ✅    | ❌        | ❌   |
| View Categories        | ✅    | ✅        | ✅   |
| Manage Categories      | ✅    | ❌        | ❌   |
| Issue/Return Books     | ✅    | ✅        | ❌   |
| View/Manage Loans      | ✅    | ✅        | ❌   |
| Manage Users           | ✅    | ❌        | ❌   |

## 📚 API Documentation

### Authentication

All endpoints (except registration) require HTTP Basic Authentication.

**Example using curl:**
```bash
curl -u admin:admin123 http://localhost:8080/api/books
```

### API Endpoints

#### 1. Authentication Endpoints

**Register New User** (Public)
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "newuser",
  "password": "password123",
  "email": "user@example.com"
}
```

**Get Current User Info** (Authenticated)
```http
GET /api/auth/me
Authorization: Basic {credentials}
```

---

#### 2. Book Endpoints

**Get All Books** (All Roles)
```http
GET /api/books
```

**Get Book by ID** (All Roles)
```http
GET /api/books/{id}
```

**Search Books** (All Roles)
```http
GET /api/books/search?keyword=harry
```

**Get Available Books** (All Roles)
```http
GET /api/books/available
```

**Get Books by Author** (All Roles)
```http
GET /api/books/author/{authorId}
```

**Get Books by Category** (All Roles)
```http
GET /api/books/category/{categoryId}
```

**Create Book** (LIBRARIAN, ADMIN)
```http
POST /api/books
Content-Type: application/json

{
  "title": "The Great Gatsby",
  "isbn": "978-0743273565",
  "description": "A novel by F. Scott Fitzgerald",
  "publishedYear": 1925,
  "publisher": "Scribner",
  "totalCopies": 5,
  "availableCopies": 5,
  "authorId": 1,
  "categoryId": 1
}
```

**Update Book** (LIBRARIAN, ADMIN)
```http
PUT /api/books/{id}
Content-Type: application/json

{
  "title": "Updated Title",
  ...
}
```

**Delete Book** (ADMIN only)
```http
DELETE /api/books/{id}
```

---

#### 3. Author Endpoints

**Get All Authors** (All Roles)
```http
GET /api/authors
```

**Get Author by ID** (All Roles)
```http
GET /api/authors/{id}
```

**Search Authors** (All Roles)
```http
GET /api/authors/search?name=rowling
```

**Create Author** (LIBRARIAN, ADMIN)
```http
POST /api/authors
Content-Type: application/json

{
  "name": "F. Scott Fitzgerald",
  "bio": "American novelist",
  "birthDate": "1896-09-24",
  "nationality": "American"
}
```

**Update Author** (LIBRARIAN, ADMIN)
```http
PUT /api/authors/{id}
```

**Delete Author** (ADMIN only)
```http
DELETE /api/authors/{id}
```

---

#### 4. Category Endpoints

**Get All Categories** (All Roles)
```http
GET /api/categories
```

**Get Category by ID** (All Roles)
```http
GET /api/categories/{id}
```

**Create Category** (ADMIN only)
```http
POST /api/categories
Content-Type: application/json

{
  "name": "Science Fiction",
  "description": "Futuristic and speculative fiction"
}
```

**Update Category** (ADMIN only)
```http
PUT /api/categories/{id}
```

**Delete Category** (ADMIN only)
```http
DELETE /api/categories/{id}
```

---

#### 5. Book Loan Endpoints (LIBRARIAN, ADMIN)

**Get All Loans**
```http
GET /api/loans
```

**Get Loan by ID**
```http
GET /api/loans/{id}
```

**Get Loans by User**
```http
GET /api/loans/user/{userId}
```

**Get Loans by Book**
```http
GET /api/loans/book/{bookId}
```

**Get Loans by Status**
```http
GET /api/loans/status/{status}
```
Status: ACTIVE, RETURNED, OVERDUE

**Get Overdue Loans**
```http
GET /api/loans/overdue
```

**Issue Book**
```http
POST /api/loans/issue
Content-Type: application/json

{
  "userId": 3,
  "bookId": 1,
  "notes": "Regular loan"
}
```

**Return Book**
```http
POST /api/loans/return/{loanId}
```

**Update Overdue Status**
```http
POST /api/loans/update-overdue
```

---

#### 6. User Management Endpoints (ADMIN only)

**Get All Users**
```http
GET /api/users
```

**Get User by ID**
```http
GET /api/users/{id}
```

**Get Users by Role**
```http
GET /api/users/role/{role}
```
Role: ADMIN, LIBRARIAN, USER

**Update User Role**
```http
PUT /api/users/{id}/role
Content-Type: application/json

{
  "role": "LIBRARIAN"
}
```

**Delete User**
```http
DELETE /api/users/{id}
```

---

## 🧪 Testing the API

### Using curl

**1. Register a new user:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"test123","email":"test@test.com"}'
```

**2. Get all books (as USER):**
```bash
curl -u john:user123 http://localhost:8080/api/books
```

**3. Create a book (as LIBRARIAN):**
```bash
curl -u librarian:lib123 -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title":"Test Book",
    "isbn":"978-1234567890",
    "publishedYear":2024,
    "totalCopies":3,
    "availableCopies":3,
    "authorId":1,
    "categoryId":1
  }'
```

**4. Issue a book (as LIBRARIAN):**
```bash
curl -u librarian:lib123 -X POST http://localhost:8080/api/loans/issue \
  -H "Content-Type: application/json" \
  -d '{"userId":3,"bookId":1}'
```

**5. Search books:**
```bash
curl -u john:user123 "http://localhost:8080/api/books/search?keyword=harry"
```

### Using Postman

1. Import the endpoints into Postman
2. Set Authorization type to "Basic Auth"
3. Use the test credentials provided above
4. Test different operations with different user roles

## 📦 Pre-loaded Sample Data

The application comes with sample data:

- **3 Users** (admin, librarian, john)
- **6 Authors** (J.K. Rowling, Stephen Hawking, etc.)
- **8 Categories** (Fiction, Science, History, etc.)
- **10 Books** (Harry Potter series, 1984, etc.)

## 🔧 Business Rules

1. **Book Availability**: `availableCopies` ≤ `totalCopies`
2. **Loan Limit**: Maximum 5 active loans per user
3. **Loan Period**: Default 14 days
4. **Fine Calculation**: $1 per day for overdue books
5. **Unique Constraints**: ISBN for books, username and email for users

## 🛠️ Project Structure

```
library-management/
├── src/
│   ├── main/
│   │   ├── java/com/library/management/
│   │   │   ├── config/              # Security & Data initialization
│   │   │   ├── controller/          # REST controllers
│   │   │   ├── dto/                 # Data Transfer Objects
│   │   │   ├── exception/           # Exception handling
│   │   │   ├── model/               # JPA entities
│   │   │   ├── repository/          # JPA repositories
│   │   │   ├── security/            # Security components
│   │   │   ├── service/             # Business logic
│   │   │   └── LibraryManagementApplication.java
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── pom.xml
└── README.md
```

## 🚨 Error Handling

The API provides meaningful error responses:

```json
{
  "success": false,
  "message": "Book not found with id: '99'",
  "timestamp": "2025-11-05T10:30:00"
}
```

**HTTP Status Codes:**
- `200 OK` - Successful GET/PUT/DELETE
- `201 Created` - Successful POST
- `400 Bad Request` - Validation errors
- `401 Unauthorized` - Authentication required
- `403 Forbidden` - Insufficient permissions
- `404 Not Found` - Resource not found
- `500 Internal Server Error` - Server errors

## 📝 Notes

- Database is in-memory (H2), data resets on restart
- Passwords are encrypted using BCrypt
- All dates/times use LocalDateTime
- JSON responses are formatted for readability
- CSRF is disabled for easier REST API testing

## 🔄 Future Enhancements

Potential improvements for production:
- JWT token-based authentication
- Persistent database (PostgreSQL/MySQL)
- Email notifications for due dates
- Book reservation system
- Fine payment tracking
- Report generation
- Pagination for large datasets
- API documentation with Swagger/OpenAPI

## 👨‍💻 Development

**Build the project:**
```bash
mvn clean install
```

**Run tests:**
```bash
mvn test
```

**Package as JAR:**
```bash
mvn package
java -jar target/library-management-1.0.0.jar
```

## 📄 License

This project is a demonstration/learning project for Spring Boot with Spring Security.

## 🤝 Contributing

This is a sample project. Feel free to fork and modify as needed.

---

**Happy Coding! 📚**


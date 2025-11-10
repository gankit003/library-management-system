# Library Management System - Quick Reference Card

## 🚀 Quick Start
```bash
# Start application
mvn spring-boot:run

# Application runs on: http://localhost:8080
# H2 Console: http://localhost:8080/h2-console
```

## 👤 Default Users
| Username | Password | Role | Access |
|----------|----------|------|--------|
| `admin` | `admin123` | ADMIN | Full access |
| `librarian` | `lib123` | LIBRARIAN | Manage books & loans |
| `john` | `user123` | USER | Read-only |

## 📚 Project Structure
```
src/main/java/com/library/management/
├── config/          → SecurityConfig, DataInitializer
├── controller/      → REST endpoints (@RestController)
├── dto/            → Data Transfer Objects
├── exception/      → Error handling
├── model/          → Domain entities (@Entity)
├── repository/     → Data access (@Repository)
├── security/       → Authentication logic
└── service/        → Business logic (@Service)
```

## 🏗️ Architecture Layers
```
Client → Controller → Service → Repository → Database
         ↓           ↓          ↓
         Security    Business   Data Access
         Validation  Logic      (Spring Data JPA)
```

## 📊 Domain Models

### Core Entities
| Entity | Description | Key Fields |
|--------|-------------|------------|
| **User** | System users | username, password, email, role |
| **Book** | Book catalog | title, isbn, author, category, availableCopies |
| **Author** | Book authors | name, bio, birthDate, nationality |
| **Category** | Book categories | name, description |
| **BookLoan** | Loan records | user, book, issueDate, dueDate, status |

### Relationships
- Book **ManyToOne** Author (many books → one author)
- Book **ManyToOne** Category (many books → one category)
- BookLoan **ManyToOne** User (many loans → one user)
- BookLoan **ManyToOne** Book (many loans → one book)

## 🔐 Security

### Authentication
- Type: **HTTP Basic Authentication**
- Format: `Authorization: Basic base64(username:password)`
- Password: **BCrypt** encrypted

### Authorization (Role-Based)
| Role | Permissions |
|------|-------------|
| **USER** | View books, authors, categories |
| **LIBRARIAN** | USER + Create/Update books & authors + Manage loans |
| **ADMIN** | LIBRARIAN + Delete any resource + Manage users & categories |

## 🌐 API Endpoints Summary

### Public (No Auth)
```
POST /api/auth/register          Register new user
```

### Authentication
```
GET  /api/auth/me                Get current user details [USER+]
```

### Books
```
GET    /api/books                Get all books [USER+]
GET    /api/books/{id}           Get book by ID [USER+]
GET    /api/books/search?keyword={keyword}  Search books [USER+]
GET    /api/books/available      Get available books [USER+]
GET    /api/books/author/{id}    Get books by author [USER+]
GET    /api/books/category/{id}  Get books by category [USER+]
POST   /api/books                Create book [LIBRARIAN+]
PUT    /api/books/{id}           Update book [LIBRARIAN+]
DELETE /api/books/{id}           Delete book [ADMIN]
```

### Authors
```
GET    /api/authors              Get all authors [USER+]
GET    /api/authors/{id}         Get author by ID [USER+]
GET    /api/authors/search?name={name}  Search authors [USER+]
POST   /api/authors              Create author [LIBRARIAN+]
PUT    /api/authors/{id}         Update author [LIBRARIAN+]
DELETE /api/authors/{id}         Delete author [ADMIN]
```

### Categories
```
GET    /api/categories           Get all categories [USER+]
GET    /api/categories/{id}      Get category by ID [USER+]
POST   /api/categories           Create category [ADMIN]
PUT    /api/categories/{id}      Update category [ADMIN]
DELETE /api/categories/{id}      Delete category [ADMIN]
```

### Book Loans
```
GET    /api/loans                Get all loans [LIBRARIAN+]
GET    /api/loans/{id}           Get loan by ID [LIBRARIAN+]
GET    /api/loans/user/{userId}  Get loans by user [LIBRARIAN+]
GET    /api/loans/book/{bookId}  Get loans by book [LIBRARIAN+]
GET    /api/loans/status/{status} Get loans by status [LIBRARIAN+]
GET    /api/loans/overdue        Get overdue loans [LIBRARIAN+]
POST   /api/loans/issue          Issue book loan [LIBRARIAN+]
POST   /api/loans/return/{id}    Return book [LIBRARIAN+]
POST   /api/loans/update-overdue Update overdue status [LIBRARIAN+]
```

### Users
```
GET    /api/users                Get all users [ADMIN]
GET    /api/users/{id}           Get user by ID [ADMIN]
GET    /api/users/role/{role}    Get users by role [ADMIN]
PUT    /api/users/{id}/role      Update user role [ADMIN]
DELETE /api/users/{id}           Delete user [ADMIN]
```

## 📝 Request Examples

### Register User
```json
POST /api/auth/register
{
  "username": "newuser",
  "password": "password123",
  "email": "user@example.com"
}
```

### Create Book
```json
POST /api/books
Authorization: Basic librarian:lib123
{
  "title": "Clean Code",
  "isbn": "978-0132350884",
  "description": "A Handbook of Agile Software Craftsmanship",
  "publishedYear": 2008,
  "publisher": "Prentice Hall",
  "totalCopies": 5,
  "availableCopies": 5,
  "authorId": 1,
  "categoryId": 1
}
```

### Issue Loan
```json
POST /api/loans/issue
Authorization: Basic librarian:lib123
{
  "userId": 3,
  "bookId": 1,
  "notes": "First time borrower"
}
```

### Update User Role
```json
PUT /api/users/3/role
Authorization: Basic admin:admin123
{
  "role": "LIBRARIAN"
}
```

## 📤 Standard Response Format

### Success Response
```json
{
  "success": true,
  "message": "Operation successful",
  "data": { ... },
  "timestamp": "2025-11-05T10:30:00"
}
```

### Error Response
```json
{
  "success": false,
  "message": "Error description",
  "data": null,
  "timestamp": "2025-11-05T10:30:00"
}
```

## 🔧 Key Annotations

### Class Level
```java
@RestController              // REST API controller
@RequestMapping("/api/...")  // Base URL path
@Service                     // Service layer
@Repository                  // Data access layer
@Entity                      // JPA entity
@Configuration               // Configuration class
```

### Method Level
```java
@GetMapping                  // HTTP GET
@PostMapping                 // HTTP POST
@PutMapping                  // HTTP PUT
@DeleteMapping               // HTTP DELETE
@PreAuthorize("hasRole...") // Security check
@Transactional              // Transaction boundary
```

### Field/Parameter Level
```java
@Id                         // Primary key
@GeneratedValue             // Auto-increment
@ManyToOne / @OneToMany     // JPA relationships
@Valid                      // Enable validation
@RequestBody                // Request body JSON
@PathVariable               // URL path variable
@RequestParam               // Query parameter
@NotBlank / @NotNull       // Validation constraints
```

## 💾 Database Configuration

### H2 In-Memory Database
```properties
JDBC URL: jdbc:h2:mem:librarydb
Username: admin
Password: admin
Driver: org.h2.Driver
```

### Access H2 Console
1. Navigate to: `http://localhost:8080/h2-console`
2. Use credentials above
3. Click Connect

## 🔍 Common Query Methods (Spring Data JPA)

```java
// Automatic CRUD
save(entity)                      // Create/Update
findById(id)                      // Read by ID
findAll()                         // Read all
deleteById(id)                    // Delete
count()                           // Count records

// Custom query methods (method naming)
findByUsername(String username)
findByTitleContaining(String keyword)
findByAvailableCopiesGreaterThan(Integer n)
findByAuthorAndCategory(Author a, Category c)
```

## 🎯 Business Rules

### Book Loans
- Default loan period: **14 days**
- Status transitions: ACTIVE → RETURNED or ACTIVE → OVERDUE
- Cannot borrow if availableCopies = 0
- Cannot borrow same book twice (active loan)

### User Roles
- New registrations default to **USER** role
- Only ADMIN can change user roles
- Cannot delete user with active loans

## 🐛 Common HTTP Status Codes

| Code | Meaning | When |
|------|---------|------|
| 200 | OK | Successful GET, PUT |
| 201 | Created | Successful POST |
| 400 | Bad Request | Validation error, business rule violation |
| 401 | Unauthorized | Invalid credentials |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource doesn't exist |
| 500 | Internal Server Error | Unexpected error |

## 🧪 Testing with Postman

### Setup
1. Import `Library-Management-API.postman_collection.json`
2. Collection variables are pre-configured
3. Each request has auth pre-set

### Test Sequence
```
1. POST /api/auth/register     → Register user
2. GET  /api/auth/me           → Verify login
3. GET  /api/books             → List books
4. GET  /api/books/search      → Search books
5. POST /api/books             → Create book (as librarian)
6. POST /api/loans/issue       → Issue loan (as librarian)
7. GET  /api/loans/user/{id}   → Check user's loans
8. POST /api/loans/return/{id} → Return book
9. GET  /api/users             → List users (as admin)
10. PUT /api/users/{id}/role   → Change role (as admin)
```

## 📚 Sample Data (Auto-initialized)

### Users (3)
- admin (ADMIN), librarian (LIBRARIAN), john (USER)

### Categories (8)
- Fiction, Science, History, Biography, Technology, Philosophy, Fantasy, Mystery

### Authors (6)
- J.K. Rowling, Stephen Hawking, Yuval Noah Harari, George Orwell, Agatha Christie, Isaac Asimov

### Books (10)
- Harry Potter series, 1984, Animal Farm, Sapiens, Brief History of Time, Murder on Orient Express, etc.

## 🔗 Key Files Reference

| File | Purpose |
|------|---------|
| `pom.xml` | Maven dependencies |
| `application.properties` | App configuration |
| `SecurityConfig.java` | Security rules |
| `DataInitializer.java` | Sample data setup |
| `GlobalExceptionHandler.java` | Error handling |
| `ApiResponse.java` | Response wrapper |
| `Library-Management-API.postman_collection.json` | Postman collection |

## 🛠️ Development Commands

```bash
# Clean and compile
mvn clean compile

# Run application
mvn spring-boot:run

# Run tests
mvn test

# Package as JAR
mvn clean package

# Run JAR
java -jar target/library-management-0.0.1-SNAPSHOT.jar
```

## 📖 Documentation Files

| File | Contents |
|------|----------|
| `README.md` | Project overview |
| `ARCHITECTURE_GUIDE.md` | Detailed architecture explanation |
| `CLASS_DIAGRAM.md` | Visual diagrams and flows |
| `POSTMAN_GUIDE.md` | API testing guide |
| `VIDEO_SCRIPT.md` | Video recording script |
| `API_EXAMPLES.md` | Request/response examples |
| `QUICK_REFERENCE.md` | This file! |

## 🎓 Key Concepts

### Dependency Injection
```java
@RequiredArgsConstructor  // Lombok generates constructor
private final BookService bookService;  // Injected by Spring
```

### Exception Handling
```java
@RestControllerAdvice  // Global exception handler
@ExceptionHandler(ResourceNotFoundException.class)
public ResponseEntity<ApiResponse> handleNotFound(...)
```

### Validation
```java
@Valid @RequestBody BookRequest request  // Triggers validation
// In DTO:
@NotBlank(message = "Title is required")
private String title;
```

### Security Check
```java
@PreAuthorize("hasRole('ADMIN')")  // Requires ADMIN role
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")  // Either role
```

---

## 💡 Quick Tips

1. **Authentication Issues?** Check username/password, verify role in database
2. **403 Forbidden?** User lacks required role for that endpoint
3. **404 Not Found?** Resource doesn't exist or wrong ID
4. **400 Bad Request?** Check request body format and required fields
5. **Can't borrow book?** Check if availableCopies > 0 and no active loan exists

---

**For detailed explanations, see ARCHITECTURE_GUIDE.md**  
**For API testing, see POSTMAN_GUIDE.md**  
**For video creation, see VIDEO_SCRIPT.md**


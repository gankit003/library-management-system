# Library Management System - Complete Architecture Guide

## 📋 Table of Contents
1. [System Overview](#system-overview)
2. [Project Structure](#project-structure)
3. [Layer-by-Layer Explanation](#layer-by-layer-explanation)
4. [Class Explanations](#class-explanations)
5. [Data Flow](#data-flow)
6. [Security Architecture](#security-architecture)
7. [API Endpoints Summary](#api-endpoints-summary)

---

## 🎯 System Overview

### What is this application?
The Library Management System is a RESTful API built with Spring Boot that helps manage:
- 📚 Books catalog
- ✍️ Authors information
- 📂 Book categories
- 📝 Book loans (borrowing/returning)
- 👥 User management with role-based access control

### Technology Stack
- **Framework**: Spring Boot 3.x
- **Language**: Java 17+
- **Database**: H2 (in-memory for development)
- **Security**: Spring Security with HTTP Basic Authentication
- **ORM**: Spring Data JPA / Hibernate
- **Build Tool**: Maven
- **API Style**: RESTful

### Key Features
- ✅ Role-based access control (USER, LIBRARIAN, ADMIN)
- ✅ CRUD operations for all entities
- ✅ Search and filter capabilities
- ✅ Book loan tracking with overdue detection
- ✅ Automated data initialization
- ✅ Global exception handling
- ✅ Input validation

---

## 📁 Project Structure

```
src/main/java/com/library/management/
├── config/                      # Configuration classes
│   ├── DataInitializer.java    # Sample data setup
│   └── SecurityConfig.java     # Security configuration
│
├── controller/                  # REST Controllers (API endpoints)
│   ├── AuthController.java     # Authentication endpoints
│   ├── BookController.java     # Book management endpoints
│   ├── AuthorController.java   # Author management endpoints
│   ├── CategoryController.java # Category management endpoints
│   ├── BookLoanController.java # Loan management endpoints
│   └── UserController.java     # User management endpoints
│
├── dto/                         # Data Transfer Objects
│   ├── ApiResponse.java        # Standard API response wrapper
│   ├── BookRequest.java        # Book creation/update request
│   ├── LoanRequest.java        # Loan creation request
│   ├── LoginRequest.java       # Login request (if needed)
│   └── RegisterRequest.java    # User registration request
│
├── exception/                   # Exception handling
│   ├── BadRequestException.java
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
│
├── model/                       # Domain entities (Database tables)
│   ├── Author.java
│   ├── Book.java
│   ├── BookLoan.java
│   ├── Category.java
│   ├── User.java
│   ├── Role.java               # User roles enum
│   └── LoanStatus.java         # Loan status enum
│
├── repository/                  # Data access layer
│   ├── AuthorRepository.java
│   ├── BookRepository.java
│   ├── BookLoanRepository.java
│   ├── CategoryRepository.java
│   └── UserRepository.java
│
├── security/                    # Security components
│   └── CustomUserDetailsService.java
│
├── service/                     # Business logic layer
│   ├── AuthorService.java
│   ├── AuthorServiceImpl.java
│   ├── BookService.java
│   ├── BookServiceImpl.java
│   ├── BookLoanService.java
│   ├── BookLoanServiceImpl.java
│   ├── CategoryService.java
│   ├── CategoryServiceImpl.java
│   ├── UserService.java
│   └── UserServiceImpl.java
│
└── LibraryManagementApplication.java  # Main application class
```

---

## 🏗️ Layer-by-Layer Explanation

### 1. **Model Layer** (Domain Entities)
**Purpose**: Represent database tables as Java objects

**Classes**:
- `User.java` - System users with roles
- `Book.java` - Book information
- `Author.java` - Author details
- `Category.java` - Book categories
- `BookLoan.java` - Loan transactions
- `Role.java` - User roles (ENUM: USER, LIBRARIAN, ADMIN)
- `LoanStatus.java` - Loan status (ENUM: ACTIVE, RETURNED, OVERDUE)

**Key Concepts**:
- JPA annotations (@Entity, @Table, @Id, etc.)
- Relationships (@ManyToOne, @OneToMany)
- Validation constraints (@NotBlank, @Size, @Email)
- Lombok annotations (@Data, @NoArgsConstructor, @AllArgsConstructor)

### 2. **Repository Layer** (Data Access)
**Purpose**: Interface between application and database

**Classes**:
- `UserRepository.java`
- `BookRepository.java`
- `AuthorRepository.java`
- `CategoryRepository.java`
- `BookLoanRepository.java`

**Key Concepts**:
- Extends `JpaRepository<Entity, ID>`
- Custom query methods using method naming conventions
- @Query annotations for complex queries
- Automatic CRUD operations

### 3. **Service Layer** (Business Logic)
**Purpose**: Contains business rules and orchestrates operations

**Pattern**: Interface + Implementation
- Interface: Defines contract (e.g., `BookService.java`)
- Implementation: Contains logic (e.g., `BookServiceImpl.java`)

**Key Responsibilities**:
- Validation of business rules
- Transaction management
- Coordination between repositories
- Data transformation

### 4. **Controller Layer** (REST API)
**Purpose**: Handle HTTP requests and responses

**Classes**:
- `AuthController.java` - /api/auth/**
- `BookController.java` - /api/books/**
- `AuthorController.java` - /api/authors/**
- `CategoryController.java` - /api/categories/**
- `BookLoanController.java` - /api/loans/**
- `UserController.java` - /api/users/**

**Key Concepts**:
- @RestController annotation
- @RequestMapping for base path
- HTTP method mappings (@GetMapping, @PostMapping, etc.)
- @PreAuthorize for role-based access
- Request/Response handling

### 5. **DTO Layer** (Data Transfer Objects)
**Purpose**: Define API request/response structures

**Why DTOs?**
- Decouple API from internal models
- Control what data is exposed
- Add validation specific to API
- Prevent over-posting attacks

### 6. **Security Layer**
**Purpose**: Authentication and Authorization

**Components**:
- `SecurityConfig.java` - Main security configuration
- `CustomUserDetailsService.java` - User authentication
- HTTP Basic Authentication
- Role-based access control
- Password encryption (BCrypt)

### 7. **Configuration Layer**
**Purpose**: Application setup and initialization

**Classes**:
- `SecurityConfig.java` - Security setup
- `DataInitializer.java` - Sample data creation

---

## 📚 Class Explanations

### Model Classes (Entities)

#### 1. **User.java**
```
Purpose: Represents system users
Database Table: users
Fields:
  - id: Primary key
  - username: Unique username
  - password: Encrypted password
  - email: User email
  - role: User role (USER, LIBRARIAN, ADMIN)
  - enabled: Account status
  - createdDate: Account creation timestamp
Relationships:
  - Can have many book loans
```

#### 2. **Book.java**
```
Purpose: Represents books in library
Database Table: books
Fields:
  - id: Primary key
  - title: Book title
  - isbn: International Standard Book Number
  - description: Book description
  - publishedYear: Year of publication
  - publisher: Publisher name
  - totalCopies: Total number of copies
  - availableCopies: Currently available copies
  - createdDate: Record creation timestamp
Relationships:
  - Belongs to one Author (@ManyToOne)
  - Belongs to one Category (@ManyToOne)
  - Can have many BookLoans (@OneToMany)
```

#### 3. **Author.java**
```
Purpose: Represents book authors
Database Table: authors
Fields:
  - id: Primary key
  - name: Author name
  - bio: Biography
  - birthDate: Date of birth
  - nationality: Author's nationality
  - createdDate: Record creation timestamp
Relationships:
  - Can have many Books (@OneToMany)
```

#### 4. **Category.java**
```
Purpose: Represents book categories
Database Table: categories
Fields:
  - id: Primary key
  - name: Category name (unique)
  - description: Category description
  - createdDate: Record creation timestamp
Relationships:
  - Can have many Books (@OneToMany)
```

#### 5. **BookLoan.java**
```
Purpose: Represents book borrowing transactions
Database Table: book_loans
Fields:
  - id: Primary key
  - issueDate: Date when book was issued
  - dueDate: Date when book should be returned
  - returnDate: Actual return date (null if not returned)
  - status: Loan status (ACTIVE, RETURNED, OVERDUE)
  - notes: Additional notes
  - createdDate: Record creation timestamp
Relationships:
  - Belongs to one User (borrower) (@ManyToOne)
  - Belongs to one Book (@ManyToOne)
  - Issued by one User (librarian) (@ManyToOne)
  - Returned to one User (librarian) (@ManyToOne)
```

### Repository Classes

#### Example: **BookRepository.java**
```java
public interface BookRepository extends JpaRepository<Book, Long> {
    // Spring Data JPA automatically provides:
    // - save(), findById(), findAll(), delete(), etc.
    
    // Custom query methods:
    List<Book> findByTitleContainingIgnoreCase(String title);
    List<Book> findByAuthor(Author author);
    List<Book> findByCategory(Category category);
    List<Book> findByAvailableCopiesGreaterThan(Integer copies);
}
```

**Key Points**:
- No implementation needed - Spring generates it
- Method names are parsed to create queries
- Supports complex queries with @Query annotation

### Service Classes

#### Pattern Used:
```
Interface (BookService.java) → Implementation (BookServiceImpl.java)
```

#### Example: **BookService.java**
```java
public interface BookService {
    List<Book> getAllBooks();
    Book getBookById(Long id);
    Book createBook(BookRequest request);
    Book updateBook(Long id, BookRequest request);
    void deleteBook(Long id);
    List<Book> searchBooks(String keyword);
    List<Book> getAvailableBooks();
}
```

#### **BookServiceImpl.java**
```
Purpose: Implements business logic for book operations

Key Methods:
1. getAllBooks() - Retrieve all books
2. getBookById(id) - Get single book (throws exception if not found)
3. createBook(request) - Create new book
   - Validates author and category exist
   - Converts DTO to entity
   - Saves to database
4. updateBook(id, request) - Update existing book
5. deleteBook(id) - Delete book
6. searchBooks(keyword) - Search by title/isbn/description
7. getAvailableBooks() - Get books with available copies
8. getBooksByAuthor(authorId) - Filter by author
9. getBooksByCategory(categoryId) - Filter by category

Dependencies:
- BookRepository
- AuthorRepository
- CategoryRepository
```

### Controller Classes

#### Example: **BookController.java**
```
Base Path: /api/books
Authentication: Required for all endpoints

Endpoints:

1. GET /api/books
   - Get all books
   - Access: USER, LIBRARIAN, ADMIN
   
2. GET /api/books/{id}
   - Get book by ID
   - Access: USER, LIBRARIAN, ADMIN
   
3. GET /api/books/search?keyword={keyword}
   - Search books
   - Access: USER, LIBRARIAN, ADMIN
   
4. GET /api/books/available
   - Get available books
   - Access: USER, LIBRARIAN, ADMIN
   
5. GET /api/books/author/{authorId}
   - Get books by author
   - Access: USER, LIBRARIAN, ADMIN
   
6. GET /api/books/category/{categoryId}
   - Get books by category
   - Access: USER, LIBRARIAN, ADMIN
   
7. POST /api/books
   - Create new book
   - Access: LIBRARIAN, ADMIN
   - Body: BookRequest JSON
   
8. PUT /api/books/{id}
   - Update book
   - Access: LIBRARIAN, ADMIN
   - Body: BookRequest JSON
   
9. DELETE /api/books/{id}
   - Delete book
   - Access: ADMIN only

Response Format: ApiResponse wrapper
```

### DTO Classes

#### **ApiResponse.java**
```java
Purpose: Standard response wrapper for all API endpoints

Structure:
{
  "success": true/false,
  "message": "Operation result message",
  "data": { ... actual data ... },
  "timestamp": "2025-11-05T10:30:00"
}

Benefits:
- Consistent response format
- Easy error handling
- Includes metadata
```

#### **BookRequest.java**
```java
Purpose: DTO for creating/updating books

Fields:
- title: Book title (required, max 200 chars)
- isbn: ISBN (required, max 20 chars)
- description: Book description (optional)
- publishedYear: Year (required, 1000-9999)
- publisher: Publisher name (optional)
- totalCopies: Total copies (required, >= 0)
- availableCopies: Available copies (required, >= 0)
- authorId: Author ID (required)
- categoryId: Category ID (required)

Validation: Jakarta Validation (@NotBlank, @Size, @Min, @Max)
```

### Security Classes

#### **SecurityConfig.java**
```
Purpose: Configure Spring Security

Key Configurations:
1. Password Encoder - BCryptPasswordEncoder
2. Authentication Provider - DaoAuthenticationProvider
3. Security Filter Chain:
   - CSRF disabled (for API)
   - Public endpoints: /h2-console/**, /api/auth/register
   - Role-based access for other endpoints
   - HTTP Basic Authentication
   - Stateless session management
   
4. Authorization Rules:
   - Books: Read (USER+), Write (LIBRARIAN+), Delete (ADMIN)
   - Authors: Read (USER+), Write (LIBRARIAN+), Delete (ADMIN)
   - Categories: Read (USER+), Write/Delete (ADMIN only)
   - Loans: All operations (LIBRARIAN+)
   - Users: All operations (ADMIN only)
```

#### **CustomUserDetailsService.java**
```
Purpose: Load user details for authentication

Key Method: loadUserByUsername(String username)
- Loads user from database
- Converts to Spring Security UserDetails
- Used by authentication provider

Implements: UserDetailsService interface
```

### Exception Classes

#### **GlobalExceptionHandler.java**
```
Purpose: Centralized exception handling

Handles:
1. ResourceNotFoundException (404)
2. BadRequestException (400)
3. MethodArgumentNotValidException (400) - Validation errors
4. AccessDeniedException (403)
5. Exception (500) - Generic errors

Response Format: ApiResponse with error details
```

### Configuration Classes

#### **DataInitializer.java**
```
Purpose: Initialize database with sample data

Implements: CommandLineRunner

On Startup Creates:
1. 3 Users:
   - admin (ADMIN role)
   - librarian (LIBRARIAN role)
   - john (USER role)

2. 8 Categories:
   - Fiction, Science, History, Biography, etc.

3. 6 Authors:
   - J.K. Rowling, Stephen Hawking, etc.

4. 10 Books:
   - Harry Potter series
   - Science books
   - Classic fiction
   - Mystery novels
```

---

## 🔄 Data Flow

### Example: Creating a New Book

```
1. CLIENT REQUEST
   POST /api/books
   Authorization: Basic <librarian-credentials>
   Body: {
     "title": "Clean Code",
     "isbn": "978-0132350884",
     "authorId": 1,
     "categoryId": 1,
     ...
   }

2. SPRING SECURITY
   ↓
   - Authenticates user
   - Checks if user has LIBRARIAN or ADMIN role
   - If not authorized → 403 Forbidden

3. CONTROLLER LAYER
   BookController.createBook()
   ↓
   - Validates request body (@Valid annotation)
   - If validation fails → 400 Bad Request
   - Calls service layer

4. SERVICE LAYER
   BookServiceImpl.createBook()
   ↓
   - Validates business rules
   - Checks if author exists (using AuthorRepository)
   - Checks if category exists (using CategoryRepository)
   - Creates Book entity from BookRequest DTO
   - Calls repository to save

5. REPOSITORY LAYER
   BookRepository.save()
   ↓
   - Saves to database
   - Returns saved entity with generated ID

6. SERVICE LAYER
   ↓
   - Returns saved Book entity

7. CONTROLLER LAYER
   ↓
   - Wraps in ApiResponse
   - Returns ResponseEntity with 201 Created status

8. CLIENT RECEIVES
   {
     "success": true,
     "message": "Book created successfully",
     "data": {
       "id": 11,
       "title": "Clean Code",
       "isbn": "978-0132350884",
       ...
     },
     "timestamp": "2025-11-05T10:30:00"
   }
```

### Example: Issuing a Book Loan

```
1. CLIENT: POST /api/loans/issue
   Body: { "userId": 3, "bookId": 1, "notes": "..." }

2. SECURITY: Verify LIBRARIAN/ADMIN role

3. CONTROLLER: BookLoanController.issueLoan()

4. SERVICE: BookLoanServiceImpl.issueLoan()
   - Get librarian user from authentication
   - Validate user exists
   - Validate book exists
   - Check if book is available (availableCopies > 0)
   - Check if user already has active loan for this book
   - Create BookLoan entity
   - Set issue date = today
   - Set due date = today + 14 days
   - Set status = ACTIVE
   - Decrement book's available copies
   - Save loan
   - Update book

5. REPOSITORY: Save loan and update book

6. RESPONSE: Return loan details with 201 Created
```

---

## 🔐 Security Architecture

### Authentication Flow

```
1. User sends request with credentials
   Authorization: Basic base64(username:password)

2. Spring Security intercepts request
   
3. CustomUserDetailsService.loadUserByUsername()
   - Queries database for user
   - Returns UserDetails object

4. DaoAuthenticationProvider
   - Compares provided password with stored hash
   - Uses BCryptPasswordEncoder

5. If successful:
   - User authenticated
   - SecurityContext populated
   - Request proceeds to controller

6. If failed:
   - 401 Unauthorized response
```

### Authorization (Role-Based Access)

```
Roles: USER < LIBRARIAN < ADMIN

USER Role:
- View books, authors, categories
- Get current user details

LIBRARIAN Role:
- All USER permissions
- Create/Update books and authors
- Manage book loans (issue, return)
- View loan history

ADMIN Role:
- All LIBRARIAN permissions
- Delete books and authors
- Manage categories (CRUD)
- Manage users (CRUD)
- Change user roles
```

### Security Annotations

```java
// Class level - applies to all methods
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")
public class BookLoanController { ... }

// Method level - specific to method
@PreAuthorize("hasRole('ADMIN')")
@DeleteMapping("/{id}")
public ResponseEntity<ApiResponse> deleteBook(@PathVariable Long id) { ... }
```

---

## 🌐 API Endpoints Summary

### Public Endpoints (No Authentication)
```
POST /api/auth/register - Register new user
```

### User Endpoints (USER, LIBRARIAN, ADMIN)
```
GET /api/auth/me - Get current user details
GET /api/books/** - All book read operations
GET /api/authors/** - All author read operations
GET /api/categories/** - All category read operations
```

### Librarian Endpoints (LIBRARIAN, ADMIN)
```
POST   /api/books - Create book
PUT    /api/books/{id} - Update book
POST   /api/authors - Create author
PUT    /api/authors/{id} - Update author
GET    /api/loans/** - All loan read operations
POST   /api/loans/issue - Issue book loan
POST   /api/loans/return/{id} - Return book
POST   /api/loans/update-overdue - Update overdue status
```

### Admin Endpoints (ADMIN only)
```
DELETE /api/books/{id} - Delete book
DELETE /api/authors/{id} - Delete author
POST   /api/categories - Create category
PUT    /api/categories/{id} - Update category
DELETE /api/categories/{id} - Delete category
GET    /api/users/** - All user operations
PUT    /api/users/{id}/role - Update user role
DELETE /api/users/{id} - Delete user
```

---

## 🎯 Key Design Patterns

### 1. **MVC Pattern** (Model-View-Controller)
- Model: Entity classes
- View: JSON responses (REST API)
- Controller: Controller classes

### 2. **Repository Pattern**
- Abstracts data access logic
- Spring Data JPA repositories

### 3. **Service Layer Pattern**
- Separates business logic from controllers
- Interface + Implementation

### 4. **DTO Pattern**
- Separates API contracts from domain models
- BookRequest, LoanRequest, etc.

### 5. **Dependency Injection**
- Spring manages object lifecycle
- @RequiredArgsConstructor (Lombok) for constructor injection

### 6. **Exception Handling**
- Global exception handler
- Custom exceptions

---

## 📊 Database Relationships

```
USER (1) ─────────────────> (N) BOOK_LOAN
     └─> issued_by_user_id
     └─> returned_to_user_id
     └─> user_id (borrower)

AUTHOR (1) ───────────────> (N) BOOK
       └─> author_id

CATEGORY (1) ─────────────> (N) BOOK
         └─> category_id

BOOK (1) ─────────────────> (N) BOOK_LOAN
     └─> book_id
```

---

## 🚀 Application Startup Flow

```
1. LibraryManagementApplication.main()
   - Spring Boot starts

2. Spring Context Initialization
   - Scans for @Component, @Service, @Repository, @Controller
   - Creates beans
   - Sets up dependency injection

3. Database Initialization
   - H2 in-memory database created
   - JPA creates tables from @Entity classes

4. Security Configuration
   - SecurityConfig applies security rules

5. DataInitializer.run()
   - Creates sample users, authors, categories, books

6. Application Ready
   - Listening on port 8080
   - Ready to accept requests
```

---

## 💡 Best Practices Implemented

1. **Separation of Concerns**: Clear layer separation
2. **DRY Principle**: Code reuse through services
3. **RESTful Design**: Proper HTTP methods and status codes
4. **Validation**: Input validation at DTO level
5. **Exception Handling**: Centralized error handling
6. **Security**: Authentication and authorization
7. **Documentation**: Code comments and this guide
8. **Consistent Responses**: ApiResponse wrapper
9. **Logging**: Structured logging throughout
10. **Configuration**: Externalized in application.properties

---

## 🎓 Learning Path

To understand this codebase, study in this order:

1. **Models** (Book, Author, User, etc.)
   - Understand entities and relationships

2. **Repositories**
   - Learn Spring Data JPA

3. **DTOs**
   - Understand data transfer objects

4. **Services**
   - Business logic implementation

5. **Controllers**
   - REST API endpoints

6. **Security**
   - Authentication and authorization

7. **Exception Handling**
   - Error management

8. **Configuration**
   - Application setup

---

## 📚 Additional Resources

- Spring Boot Documentation: https://spring.io/projects/spring-boot
- Spring Security: https://spring.io/projects/spring-security
- Spring Data JPA: https://spring.io/projects/spring-data-jpa
- REST API Design: https://restfulapi.net/
- JPA Relationships: https://www.baeldung.com/jpa-hibernate-associations

---

**This architecture supports scalability, maintainability, and follows industry best practices for enterprise Java applications.**


# Library Management System - Class Diagrams & Visual Guide

## 📋 Table of Contents
1. [System Architecture Diagram](#system-architecture-diagram)
2. [Class Relationships](#class-relationships)
3. [Layer Architecture](#layer-architecture)
4. [API Flow Diagrams](#api-flow-diagrams)
5. [Database Schema](#database-schema)
6. [Security Flow](#security-flow)

---

## 🏗️ System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                         CLIENT LAYER                             │
│  (Postman, Browser, Mobile App, Frontend Application)           │
└─────────────────────────┬───────────────────────────────────────┘
                          │ HTTP/REST
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                            │
│                     (@RestController)                            │
├─────────────────────────────────────────────────────────────────┤
│  AuthController  │  BookController  │  AuthorController          │
│  CategoryController │ BookLoanController │ UserController        │
└─────────────────────────┬───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                      BUSINESS LAYER                              │
│                       (@Service)                                 │
├─────────────────────────────────────────────────────────────────┤
│  UserServiceImpl  │  BookServiceImpl  │  AuthorServiceImpl       │
│  CategoryServiceImpl │ BookLoanServiceImpl                       │
└─────────────────────────┬───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                    PERSISTENCE LAYER                             │
│                      (@Repository)                               │
├─────────────────────────────────────────────────────────────────┤
│  UserRepository  │  BookRepository  │  AuthorRepository          │
│  CategoryRepository │ BookLoanRepository                         │
└─────────────────────────┬───────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────────────┐
│                       DATABASE LAYER                             │
│                      H2 Database (In-Memory)                     │
├─────────────────────────────────────────────────────────────────┤
│  users │ books │ authors │ categories │ book_loans              │
└─────────────────────────────────────────────────────────────────┘

Cross-Cutting Concerns:
┌─────────────────────────────────────────────────────────────────┐
│ Spring Security (Authentication & Authorization)                 │
│ Exception Handling (GlobalExceptionHandler)                      │
│ Validation (Jakarta Validation)                                  │
│ Logging (SLF4J + Logback)                                        │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🔗 Class Relationships

### Complete Domain Model

```
┌──────────────────┐
│      User        │
├──────────────────┤
│ - id: Long       │
│ - username       │◄───┐
│ - password       │    │
│ - email          │    │
│ - role: Role     │    │
│ - enabled        │    │  Issues
└────────┬─────────┘    │
         │              │
         │ Borrows      │
         ▼              │
┌─────────────────────────────────┐
│        BookLoan                 │
├─────────────────────────────────┤
│ - id: Long                      │
│ - issueDate                     │
│ - dueDate                       │
│ - returnDate                    │
│ - status: LoanStatus            │
│ - notes                         │
│ - user: User ──────────────────┐│
│ - book: Book ──────────┐       ││
│ - issuedBy: User ──────┼───────┘│
│ - returnedBy: User ────┘        │
└───────────────┬─────────────────┘
                │
                │ Has many
                ▼
┌────────────────────────┐
│        Book            │
├────────────────────────┤
│ - id: Long             │
│ - title                │
│ - isbn                 │
│ - description          │
│ - publishedYear        │
│ - publisher            │
│ - totalCopies          │
│ - availableCopies      │
│ - author: Author ──────┼───────┐
│ - category: Category ──┼────┐  │
└────────────────────────┘    │  │
                              │  │
                  ┌───────────┘  │
                  │ Has many     │ Has many
                  ▼              ▼
       ┌─────────────────┐  ┌──────────────┐
       │   Category      │  │   Author     │
       ├─────────────────┤  ├──────────────┤
       │ - id: Long      │  │ - id: Long   │
       │ - name          │  │ - name       │
       │ - description   │  │ - bio        │
       └─────────────────┘  │ - birthDate  │
                            │ - nationality│
                            └──────────────┘

Enumerations:
┌─────────────┐        ┌──────────────┐
│    Role     │        │ LoanStatus   │
├─────────────┤        ├──────────────┤
│ USER        │        │ ACTIVE       │
│ LIBRARIAN   │        │ RETURNED     │
│ ADMIN       │        │ OVERDUE      │
└─────────────┘        └──────────────┘
```

### Detailed Book Relationships

```
                ┌──────────────────┐
                │     Author       │
                │   (1 author)     │
                └────────┬─────────┘
                         │
                         │ writes
                         ▼
                ┌──────────────────┐
       ┌────────►     Book         │
       │        │   (N books)      │
       │        └────────┬─────────┘
       │                 │
       │                 │ categorized_as
       │                 ▼
       │        ┌──────────────────┐
       │        │    Category      │
       │        │  (1 category)    │
       │        └──────────────────┘
       │
       │ loaned_in
       │
┌──────┴──────────────────┐
│      BookLoan           │
│   (N book loans)        │
└──────┬──────────────────┘
       │
       │ borrowed_by
       ▼
┌──────────────────────────┐
│         User             │
│      (1 user)            │
└──────────────────────────┘
```

---

## 📚 Layer Architecture

### Layered Architecture with Dependencies

```
┌─────────────────────────────────────────────────────────────┐
│                    CONTROLLER LAYER                          │
│  Role: Handle HTTP requests/responses                        │
│  Dependencies: ↓ Service Layer                               │
├──────────────────────────────────────────────────────────────┤
│  BookController                                              │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ @RestController                                      │    │
│  │ @RequestMapping("/api/books")                        │    │
│  │                                                       │    │
│  │ - bookService: BookService (injected)                │    │
│  │                                                       │    │
│  │ Methods:                                             │    │
│  │ + getAllBooks(): ResponseEntity                      │    │
│  │ + getBookById(id): ResponseEntity                    │    │
│  │ + createBook(request): ResponseEntity                │    │
│  │ + updateBook(id, request): ResponseEntity            │    │
│  │ + deleteBook(id): ResponseEntity                     │    │
│  └─────────────────────────────────────────────────────┘    │
└────────────────────────┬─────────────────────────────────────┘
                         │ calls
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                     SERVICE LAYER                            │
│  Role: Business logic & orchestration                        │
│  Dependencies: ↓ Repository Layer                            │
├──────────────────────────────────────────────────────────────┤
│  BookServiceImpl implements BookService                      │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ @Service                                             │    │
│  │                                                       │    │
│  │ Dependencies (injected):                             │    │
│  │ - bookRepository: BookRepository                     │    │
│  │ - authorRepository: AuthorRepository                 │    │
│  │ - categoryRepository: CategoryRepository             │    │
│  │                                                       │    │
│  │ Methods:                                             │    │
│  │ + getAllBooks(): List<Book>                          │    │
│  │ + getBookById(id): Book                              │    │
│  │ + createBook(request): Book                          │    │
│  │   • Validate author exists                           │    │
│  │   • Validate category exists                         │    │
│  │   • Convert DTO to entity                            │    │
│  │   • Save and return                                  │    │
│  │ + updateBook(id, request): Book                      │    │
│  │ + deleteBook(id): void                               │    │
│  └─────────────────────────────────────────────────────┘    │
└────────────────────────┬─────────────────────────────────────┘
                         │ calls
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                   REPOSITORY LAYER                           │
│  Role: Database operations                                   │
│  Dependencies: ↓ JPA/Hibernate → Database                    │
├──────────────────────────────────────────────────────────────┤
│  BookRepository extends JpaRepository<Book, Long>            │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ @Repository                                          │    │
│  │                                                       │    │
│  │ Inherited methods (from JpaRepository):             │    │
│  │ + save(book): Book                                   │    │
│  │ + findById(id): Optional<Book>                       │    │
│  │ + findAll(): List<Book>                              │    │
│  │ + deleteById(id): void                               │    │
│  │ + count(): long                                      │    │
│  │                                                       │    │
│  │ Custom query methods:                                │    │
│  │ + findByTitleContainingIgnoreCase(title): List      │    │
│  │ + findByAuthor(author): List<Book>                   │    │
│  │ + findByCategory(category): List<Book>               │    │
│  │ + findByAvailableCopiesGreaterThan(n): List         │    │
│  └─────────────────────────────────────────────────────┘    │
└────────────────────────┬─────────────────────────────────────┘
                         │ uses
                         ▼
┌─────────────────────────────────────────────────────────────┐
│                       MODEL LAYER                            │
│  Role: Domain entities (Database tables)                     │
├──────────────────────────────────────────────────────────────┤
│  Book                                                        │
│  ┌─────────────────────────────────────────────────────┐    │
│  │ @Entity                                              │    │
│  │ @Table(name = "books")                               │    │
│  │                                                       │    │
│  │ Fields:                                              │    │
│  │ @Id @GeneratedValue                                  │    │
│  │ - id: Long                                           │    │
│  │ - title: String                                      │    │
│  │ - isbn: String                                       │    │
│  │ - description: String                                │    │
│  │ - publishedYear: Integer                             │    │
│  │ - publisher: String                                  │    │
│  │ - totalCopies: Integer                               │    │
│  │ - availableCopies: Integer                           │    │
│  │                                                       │    │
│  │ Relationships:                                       │    │
│  │ @ManyToOne                                           │    │
│  │ - author: Author                                     │    │
│  │ @ManyToOne                                           │    │
│  │ - category: Category                                 │    │
│  │ @OneToMany(mappedBy = "book")                        │    │
│  │ - bookLoans: List<BookLoan>                          │    │
│  └─────────────────────────────────────────────────────┘    │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔄 API Flow Diagrams

### Flow 1: GET Request (Retrieve All Books)

```
  Client                Controller              Service              Repository           Database
    │                       │                      │                      │                    │
    │  GET /api/books       │                      │                      │                    │
    ├──────────────────────►│                      │                      │                    │
    │  Basic Auth           │                      │                      │                    │
    │                       │                      │                      │                    │
    │                       │ getAllBooks()        │                      │                    │
    │                       ├─────────────────────►│                      │                    │
    │                       │                      │ findAll()            │                    │
    │                       │                      ├─────────────────────►│                    │
    │                       │                      │                      │ SELECT * FROM books│
    │                       │                      │                      ├───────────────────►│
    │                       │                      │                      │ Result Set         │
    │                       │                      │                      │◄───────────────────┤
    │                       │                      │ List<Book>           │                    │
    │                       │                      │◄─────────────────────┤                    │
    │                       │ List<Book>           │                      │                    │
    │                       │◄─────────────────────┤                      │                    │
    │                       │                      │                      │                    │
    │  200 OK               │                      │                      │                    │
    │  ApiResponse(books)   │                      │                      │                    │
    │◄──────────────────────┤                      │                      │                    │
    │                       │                      │                      │                    │
```

### Flow 2: POST Request (Create New Book)

```
  Client             Controller           Service          AuthorRepo    CategoryRepo    BookRepo    Database
    │                    │                   │                  │              │             │            │
    │ POST /api/books    │                   │                  │              │             │            │
    ├───────────────────►│                   │                  │              │             │            │
    │ BookRequest JSON   │                   │                  │              │             │            │
    │                    │                   │                  │              │             │            │
    │                    │ @Valid            │                  │              │             │            │
    │                    │ validation OK     │                  │              │             │            │
    │                    │                   │                  │              │             │            │
    │                    │ createBook(req)   │                  │              │             │            │
    │                    ├──────────────────►│                  │              │             │            │
    │                    │                   │ findById(authId) │              │             │            │
    │                    │                   ├─────────────────►│              │             │            │
    │                    │                   │ Author           │              │             │            │
    │                    │                   │◄─────────────────┤              │             │            │
    │                    │                   │                  │              │             │            │
    │                    │                   │ findById(catId)  │              │             │            │
    │                    │                   ├──────────────────┼─────────────►│             │            │
    │                    │                   │ Category         │              │             │            │
    │                    │                   │◄─────────────────┼──────────────┤             │            │
    │                    │                   │                  │              │             │            │
    │                    │                   │ Create Book entity               │             │            │
    │                    │                   │ Set properties   │              │             │            │
    │                    │                   │                  │              │             │            │
    │                    │                   │ save(book)       │              │             │            │
    │                    │                   ├──────────────────┼──────────────┼────────────►│            │
    │                    │                   │                  │              │             │ INSERT     │
    │                    │                   │                  │              │             ├───────────►│
    │                    │                   │                  │              │             │ Book saved │
    │                    │                   │                  │              │             │◄───────────┤
    │                    │                   │ Saved Book (with ID)            │             │            │
    │                    │                   │◄─────────────────┼──────────────┼─────────────┤            │
    │                    │ Book              │                  │              │             │            │
    │                    │◄──────────────────┤                  │              │             │            │
    │                    │                   │                  │              │             │            │
    │ 201 CREATED        │                   │                  │              │             │            │
    │ ApiResponse(book)  │                   │                  │              │             │            │
    │◄───────────────────┤                   │                  │              │             │            │
    │                    │                   │                  │              │             │            │
```

### Flow 3: Loan Management (Issue Book)

```
  Client            Controller          Service         UserRepo   BookRepo   LoanRepo    Database
    │                   │                  │                │          │          │           │
    │ POST /api/loans/  │                  │                │          │          │           │
    │      issue        │                  │                │          │          │           │
    ├──────────────────►│                  │                │          │          │           │
    │ LoanRequest       │                  │                │          │          │           │
    │ {userId, bookId}  │                  │                │          │          │           │
    │                   │                  │                │          │          │           │
    │                   │ issueLoan()      │                │          │          │           │
    │                   ├─────────────────►│                │          │          │           │
    │                   │                  │ findById(uId)  │          │          │           │
    │                   │                  ├───────────────►│          │          │           │
    │                   │                  │ User           │          │          │           │
    │                   │                  │◄───────────────┤          │          │           │
    │                   │                  │                │          │          │           │
    │                   │                  │ findById(bId)  │          │          │           │
    │                   │                  ├────────────────┼─────────►│          │           │
    │                   │                  │ Book           │          │          │           │
    │                   │                  │◄───────────────┼──────────┤          │           │
    │                   │                  │                │          │          │           │
    │                   │                  │ Check available│          │          │           │
    │                   │                  │ copies > 0?    │          │          │           │
    │                   │                  │ ✓ Yes          │          │          │           │
    │                   │                  │                │          │          │           │
    │                   │                  │ Create Loan    │          │          │           │
    │                   │                  │ Set dates      │          │          │           │
    │                   │                  │ Status=ACTIVE  │          │          │           │
    │                   │                  │                │          │          │           │
    │                   │                  │ Decrease       │          │          │           │
    │                   │                  │ available      │          │          │           │
    │                   │                  │ copies         │          │          │           │
    │                   │                  │                │          │          │           │
    │                   │                  │ save(loan)     │          │          │           │
    │                   │                  ├────────────────┼──────────┼─────────►│           │
    │                   │                  │                │          │          │ INSERT    │
    │                   │                  │                │          │          ├──────────►│
    │                   │                  │                │          │          │◄──────────┤
    │                   │                  │ save(book)     │          │          │           │
    │                   │                  ├────────────────┼─────────►│          │           │
    │                   │                  │                │          │ UPDATE   │           │
    │                   │                  │                │          ├──────────┼──────────►│
    │                   │                  │                │          │          │◄──────────┤
    │                   │                  │ BookLoan       │          │          │           │
    │                   │                  │◄───────────────┼──────────┼──────────┤           │
    │                   │ BookLoan         │                │          │          │           │
    │                   │◄─────────────────┤                │          │          │           │
    │ 201 CREATED       │                  │                │          │          │           │
    │ ApiResponse(loan) │                  │                │          │          │           │
    │◄──────────────────┤                  │                │          │          │           │
    │                   │                  │                │          │          │           │
```

---

## 🗄️ Database Schema

```
┌─────────────────────────────────────────────────────────────────────┐
│                            USERS Table                               │
├──────────────┬──────────────┬─────────────┬──────────────┬─────────┤
│ Column       │ Type         │ Constraints │ Default      │ Index   │
├──────────────┼──────────────┼─────────────┼──────────────┼─────────┤
│ id           │ BIGINT       │ PK, AUTO    │              │ PRIMARY │
│ username     │ VARCHAR(50)  │ UNIQUE, NN  │              │ UNIQUE  │
│ password     │ VARCHAR(255) │ NN          │              │         │
│ email        │ VARCHAR(100) │ UNIQUE, NN  │              │ UNIQUE  │
│ role         │ VARCHAR(20)  │ NN          │              │         │
│ enabled      │ BOOLEAN      │ NN          │ true         │         │
│ created_date │ TIMESTAMP    │ NN          │ CURRENT_TS   │         │
└──────────────┴──────────────┴─────────────┴──────────────┴─────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                          AUTHORS Table                               │
├──────────────┬──────────────┬─────────────┬──────────────┬─────────┤
│ Column       │ Type         │ Constraints │ Default      │ Index   │
├──────────────┼──────────────┼─────────────┼──────────────┼─────────┤
│ id           │ BIGINT       │ PK, AUTO    │              │ PRIMARY │
│ name         │ VARCHAR(100) │ NN          │              │         │
│ bio          │ TEXT         │             │              │         │
│ birth_date   │ DATE         │             │              │         │
│ nationality  │ VARCHAR(50)  │             │              │         │
│ created_date │ TIMESTAMP    │ NN          │ CURRENT_TS   │         │
└──────────────┴──────────────┴─────────────┴──────────────┴─────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        CATEGORIES Table                              │
├──────────────┬──────────────┬─────────────┬──────────────┬─────────┤
│ Column       │ Type         │ Constraints │ Default      │ Index   │
├──────────────┼──────────────┼─────────────┼──────────────┼─────────┤
│ id           │ BIGINT       │ PK, AUTO    │              │ PRIMARY │
│ name         │ VARCHAR(50)  │ UNIQUE, NN  │              │ UNIQUE  │
│ description  │ VARCHAR(255) │             │              │         │
│ created_date │ TIMESTAMP    │ NN          │ CURRENT_TS   │         │
└──────────────┴──────────────┴─────────────┴──────────────┴─────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                           BOOKS Table                                │
├──────────────────┬──────────────┬─────────────┬────────┬───────────┤
│ Column           │ Type         │ Constraints │ Default│ Index     │
├──────────────────┼──────────────┼─────────────┼────────┼───────────┤
│ id               │ BIGINT       │ PK, AUTO    │        │ PRIMARY   │
│ title            │ VARCHAR(200) │ NN          │        │           │
│ isbn             │ VARCHAR(20)  │ UNIQUE, NN  │        │ UNIQUE    │
│ description      │ TEXT         │             │        │           │
│ published_year   │ INTEGER      │ NN          │        │           │
│ publisher        │ VARCHAR(100) │             │        │           │
│ total_copies     │ INTEGER      │ NN          │        │           │
│ available_copies │ INTEGER      │ NN          │        │           │
│ author_id        │ BIGINT       │ FK, NN      │        │ FOREIGN   │
│ category_id      │ BIGINT       │ FK, NN      │        │ FOREIGN   │
│ created_date     │ TIMESTAMP    │ NN          │ CUR_TS │           │
├──────────────────┴──────────────┴─────────────┴────────┴───────────┤
│ FOREIGN KEY (author_id) REFERENCES authors(id)                      │
│ FOREIGN KEY (category_id) REFERENCES categories(id)                 │
└─────────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────────┐
│                        BOOK_LOANS Table                              │
├────────────────────┬──────────────┬─────────────┬──────┬───────────┤
│ Column             │ Type         │ Constraints │ Def  │ Index     │
├────────────────────┼──────────────┼─────────────┼──────┼───────────┤
│ id                 │ BIGINT       │ PK, AUTO    │      │ PRIMARY   │
│ user_id            │ BIGINT       │ FK, NN      │      │ FOREIGN   │
│ book_id            │ BIGINT       │ FK, NN      │      │ FOREIGN   │
│ issued_by_user_id  │ BIGINT       │ FK, NN      │      │ FOREIGN   │
│ returned_to_user_id│ BIGINT       │ FK          │      │ FOREIGN   │
│ issue_date         │ DATE         │ NN          │      │           │
│ due_date           │ DATE         │ NN          │      │           │
│ return_date        │ DATE         │             │      │           │
│ status             │ VARCHAR(20)  │ NN          │      │           │
│ notes              │ TEXT         │             │      │           │
│ created_date       │ TIMESTAMP    │ NN          │CUR_TS│           │
├────────────────────┴──────────────┴─────────────┴──────┴───────────┤
│ FOREIGN KEY (user_id) REFERENCES users(id)                          │
│ FOREIGN KEY (book_id) REFERENCES books(id)                          │
│ FOREIGN KEY (issued_by_user_id) REFERENCES users(id)                │
│ FOREIGN KEY (returned_to_user_id) REFERENCES users(id)              │
└─────────────────────────────────────────────────────────────────────┘

Legend:
PK = Primary Key
FK = Foreign Key
NN = Not Null
AUTO = Auto Increment
CUR_TS = Current Timestamp
```

---

## 🔐 Security Flow

### Authentication Flow

```
┌─────────────┐
│   Client    │
│  (Postman)  │
└──────┬──────┘
       │
       │ 1. HTTP Request with Basic Auth Header
       │    Authorization: Basic base64(username:password)
       ▼
┌────────────────────────────────────────┐
│    Spring Security Filter Chain        │
├────────────────────────────────────────┤
│  BasicAuthenticationFilter             │
│  • Extracts credentials from header    │
│  • Decodes Base64                      │
└──────┬─────────────────────────────────┘
       │
       │ 2. Load User Details
       ▼
┌────────────────────────────────────────┐
│  CustomUserDetailsService              │
├────────────────────────────────────────┤
│  loadUserByUsername(username)          │
│  • Query UserRepository                │
│  • Find user by username               │
│  • Convert to UserDetails              │
└──────┬─────────────────────────────────┘
       │
       │ 3. User object retrieved
       ▼
┌────────────────────────────────────────┐
│  DaoAuthenticationProvider             │
├────────────────────────────────────────┤
│  • Compare passwords                   │
│  • BCryptPasswordEncoder               │
│    - Hashed password from DB           │
│    - Plain password from request       │
└──────┬─────────────────────────────────┘
       │
       ├──────── 4a. Password Match ────────►  ┌──────────────────────┐
       │                                        │ Authentication       │
       │                                        │ Success              │
       │                                        ├──────────────────────┤
       │                                        │ • Set SecurityContext│
       │                                        │ • Populate principal │
       │                                        │ • Continue to        │
       │                                        │   controller         │
       │                                        └──────────────────────┘
       │
       └──── 4b. Password Mismatch ─────────►  ┌──────────────────────┐
                                                │ Authentication       │
                                                │ Failed               │
                                                ├──────────────────────┤
                                                │ Return:              │
                                                │ 401 Unauthorized     │
                                                └──────────────────────┘
```

### Authorization Flow (Role-Based)

```
                        ┌──────────────────────┐
                        │  Authenticated User  │
                        │  username: "john"    │
                        │  role: USER          │
                        └──────────┬───────────┘
                                   │
                ┌──────────────────┴──────────────────┐
                │                                     │
        Tries to access:                      Tries to access:
        GET /api/books                        POST /api/books
                │                                     │
                ▼                                     ▼
    ┌─────────────────────────┐         ┌─────────────────────────┐
    │ @PreAuthorize           │         │ @PreAuthorize           │
    │ hasAnyRole('USER',      │         │ hasAnyRole('LIBRARIAN', │
    │ 'LIBRARIAN', 'ADMIN')   │         │ 'ADMIN')                │
    └──────────┬──────────────┘         └──────────┬──────────────┘
               │                                   │
               │ Check: USER in list?              │ Check: USER in list?
               │ ✓ YES                             │ ✗ NO
               ▼                                   ▼
    ┌─────────────────────────┐         ┌─────────────────────────┐
    │    GRANTED              │         │    DENIED               │
    │    Proceed to           │         │    Return:              │
    │    Controller           │         │    403 Forbidden        │
    └─────────────────────────┘         └─────────────────────────┘

Role Hierarchy:
┌──────────┐
│   ADMIN  │ ◄─── Highest privileges
├──────────┤
│  DELETE all resources
│  MANAGE users
│  MANAGE categories
│  All LIBRARIAN permissions
└──────────┘
     ▲
     │
┌──────────┐
│LIBRARIAN │
├──────────┤
│  CREATE/UPDATE books
│  CREATE/UPDATE authors
│  ISSUE/RETURN loans
│  All USER permissions
└──────────┘
     ▲
     │
┌──────────┐
│   USER   │ ◄─── Basic privileges
├──────────┤
│  READ books
│  READ authors
│  READ categories
│  VIEW own details
└──────────┘
```

---

## 📊 Request/Response Flow with All Layers

```
Complete Request Lifecycle:

   CLIENT
     │
     │ POST /api/books
     │ Authorization: Basic bGlicmFyaWFuOmxpYjEyMw==
     │ Content-Type: application/json
     │ Body: { "title": "...", "authorId": 1, ... }
     ▼
┌─────────────────────────────────────────────────────────┐
│  SECURITY FILTER CHAIN                                  │
│  1. BasicAuthenticationFilter                           │
│     • Decode credentials                                │
│     • Load user: "librarian"                            │
│     • Verify password                                   │
│     • Set SecurityContext                               │
│  2. AuthorizationFilter                                 │
│     • Check @PreAuthorize annotation                    │
│     • Verify LIBRARIAN role ✓                           │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  VALIDATION                                             │
│  • @Valid annotation triggers                           │
│  • Jakarta Validation checks BookRequest:               │
│    - title: not blank ✓                                 │
│    - isbn: not blank, max 20 chars ✓                    │
│    - publishedYear: 1000-9999 ✓                         │
│    - totalCopies: >= 0 ✓                                │
│    - authorId: not null ✓                               │
│    - categoryId: not null ✓                             │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  CONTROLLER LAYER                                       │
│  BookController.createBook(BookRequest request)         │
│  • Receives validated request                           │
│  • Calls: bookService.createBook(request)               │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  SERVICE LAYER                                          │
│  BookServiceImpl.createBook(BookRequest request)        │
│                                                         │
│  Step 1: Validate Author exists                         │
│    authorRepository.findById(request.getAuthorId())     │
│    → Author found ✓                                     │
│                                                         │
│  Step 2: Validate Category exists                       │
│    categoryRepository.findById(request.getCategoryId()) │
│    → Category found ✓                                   │
│                                                         │
│  Step 3: Create Book entity                             │
│    book = new Book()                                    │
│    book.setTitle(request.getTitle())                    │
│    book.setIsbn(request.getIsbn())                      │
│    ... (set all fields)                                 │
│    book.setAuthor(author)                               │
│    book.setCategory(category)                           │
│                                                         │
│  Step 4: Save book                                      │
│    bookRepository.save(book)                            │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  REPOSITORY LAYER                                       │
│  BookRepository.save(Book book)                         │
│  • Spring Data JPA handles implementation               │
│  • Generates SQL INSERT statement                       │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  JPA / HIBERNATE                                        │
│  • Converts entity to SQL                               │
│  • Manages transaction                                  │
│  • Executes query                                       │
│                                                         │
│  SQL Generated:                                         │
│  INSERT INTO books (title, isbn, description, ...)      │
│  VALUES (?, ?, ?, ...)                                  │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  DATABASE (H2)                                          │
│  • Executes INSERT                                      │
│  • Generates ID (auto-increment)                        │
│  • Returns saved record                                 │
│    id = 11 (new)                                        │
└────────────────────┬────────────────────────────────────┘
                     │
                     │ (Return path - bubbling up)
                     ▼
     JPA returns Book with ID → Repository returns Book
                     ▼
     Service returns Book → Controller receives Book
                     ▼
┌─────────────────────────────────────────────────────────┐
│  CONTROLLER                                             │
│  • Wraps response in ApiResponse                        │
│    ApiResponse.success("Book created", book)            │
│  • Returns ResponseEntity                               │
│    new ResponseEntity<>(response, HttpStatus.CREATED)   │
└────────────────────┬────────────────────────────────────┘
                     ▼
┌─────────────────────────────────────────────────────────┐
│  SPRING MVC                                             │
│  • Converts ApiResponse to JSON                         │
│  • Sets HTTP status: 201 Created                        │
│  • Sets response headers                                │
└────────────────────┬────────────────────────────────────┘
                     ▼
     CLIENT receives:
     HTTP/1.1 201 Created
     Content-Type: application/json
     
     {
       "success": true,
       "message": "Book created successfully",
       "data": {
         "id": 11,
         "title": "...",
         "isbn": "...",
         ...
       },
       "timestamp": "2025-11-05T10:30:00"
     }
```

---

This visual guide provides all the diagrams and flows you need to create comprehensive video documentation! 📹


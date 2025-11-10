# API Testing Examples

Quick reference for testing the Library Management System API.

## Base Configuration

- **Base URL**: `http://localhost:8080/api`
- **Authentication**: HTTP Basic Auth

## Test Users

```
ADMIN:     username=admin      password=admin123
LIBRARIAN: username=librarian  password=lib123
USER:      username=john       password=user123
```

---

## Quick Test Scenarios

### Scenario 1: User Registration & Login

```bash
# 1. Register a new user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "alice",
    "password": "alice123",
    "email": "alice@library.com"
  }'

# 2. Get current user info
curl -u alice:alice123 http://localhost:8080/api/auth/me
```

### Scenario 2: Browse Books (USER Role)

```bash
# Get all books
curl -u john:user123 http://localhost:8080/api/books

# Search for books
curl -u john:user123 "http://localhost:8080/api/books/search?keyword=harry"

# Get available books
curl -u john:user123 http://localhost:8080/api/books/available

# Get book by ID
curl -u john:user123 http://localhost:8080/api/books/1

# Get books by category
curl -u john:user123 http://localhost:8080/api/books/category/1

# Get books by author
curl -u john:user123 http://localhost:8080/api/books/author/1
```

### Scenario 3: Manage Books (LIBRARIAN Role)

```bash
# Get all authors
curl -u librarian:lib123 http://localhost:8080/api/authors

# Get all categories
curl -u librarian:lib123 http://localhost:8080/api/categories

# Create a new book
curl -u librarian:lib123 -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "The Hobbit",
    "isbn": "978-0547928227",
    "description": "A fantasy novel by J.R.R. Tolkien",
    "publishedYear": 1937,
    "publisher": "George Allen & Unwin",
    "totalCopies": 4,
    "availableCopies": 4,
    "authorId": 1,
    "categoryId": 7
  }'

# Update a book
curl -u librarian:lib123 -X PUT http://localhost:8080/api/books/1 \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Updated Title",
    "isbn": "978-0747532699",
    "publishedYear": 1997,
    "totalCopies": 6,
    "availableCopies": 6,
    "authorId": 1,
    "categoryId": 7
  }'

# Try to delete (should fail - only ADMIN can delete)
curl -u librarian:lib123 -X DELETE http://localhost:8080/api/books/1
```

### Scenario 4: Manage Authors & Categories (LIBRARIAN)

```bash
# Create a new author
curl -u librarian:lib123 -X POST http://localhost:8080/api/authors \
  -H "Content-Type: application/json" \
  -d '{
    "name": "J.R.R. Tolkien",
    "bio": "English writer, poet, philologist",
    "birthDate": "1892-01-03",
    "nationality": "British"
  }'

# Update an author
curl -u librarian:lib123 -X PUT http://localhost:8080/api/authors/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "J.K. Rowling",
    "bio": "Updated biography",
    "birthDate": "1965-07-31",
    "nationality": "British"
  }'

# Search authors
curl -u librarian:lib123 "http://localhost:8080/api/authors/search?name=rowling"

# Try to create category (should fail - only ADMIN can manage categories)
curl -u librarian:lib123 -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Horror",
    "description": "Horror and thriller books"
  }'
```

### Scenario 5: Issue & Return Books (LIBRARIAN)

```bash
# Get all users to find user ID
curl -u admin:admin123 http://localhost:8080/api/users

# Issue a book to a user
curl -u librarian:lib123 -X POST http://localhost:8080/api/loans/issue \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 3,
    "bookId": 1,
    "notes": "First loan for user"
  }'

# Get all active loans
curl -u librarian:lib123 http://localhost:8080/api/loans

# Get loans by user
curl -u librarian:lib123 http://localhost:8080/api/loans/user/3

# Get loans by book
curl -u librarian:lib123 http://localhost:8080/api/loans/book/1

# Get active loans
curl -u librarian:lib123 http://localhost:8080/api/loans/status/active

# Return a book (replace {loanId} with actual loan ID from previous response)
curl -u librarian:lib123 -X POST http://localhost:8080/api/loans/return/1

# Get overdue loans
curl -u librarian:lib123 http://localhost:8080/api/loans/overdue

# Update overdue status
curl -u librarian:lib123 -X POST http://localhost:8080/api/loans/update-overdue
```

### Scenario 6: Admin Operations

```bash
# Get all users
curl -u admin:admin123 http://localhost:8080/api/users

# Get users by role
curl -u admin:admin123 http://localhost:8080/api/users/role/USER

# Update user role (promote user to librarian)
curl -u admin:admin123 -X PUT http://localhost:8080/api/users/3/role \
  -H "Content-Type: application/json" \
  -d '{"role": "LIBRARIAN"}'

# Create a category (ADMIN only)
curl -u admin:admin123 -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Romance",
    "description": "Romantic novels"
  }'

# Update a category
curl -u admin:admin123 -X PUT http://localhost:8080/api/categories/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Fiction",
    "description": "Updated description for fiction"
  }'

# Delete a book (ADMIN only)
curl -u admin:admin123 -X DELETE http://localhost:8080/api/books/10

# Delete a category
curl -u admin:admin123 -X DELETE http://localhost:8080/api/categories/8

# Delete a user
curl -u admin:admin123 -X DELETE http://localhost:8080/api/users/3
```

---

## Testing Permission Restrictions

### Test 1: USER trying to create a book (should fail)
```bash
curl -u john:user123 -X POST http://localhost:8080/api/books \
  -H "Content-Type: application/json" \
  -d '{
    "title": "Test Book",
    "isbn": "978-1234567890",
    "publishedYear": 2024,
    "totalCopies": 1,
    "availableCopies": 1,
    "authorId": 1,
    "categoryId": 1
  }'
```
Expected: `403 Forbidden`

### Test 2: LIBRARIAN trying to delete a book (should fail)
```bash
curl -u librarian:lib123 -X DELETE http://localhost:8080/api/books/1
```
Expected: `403 Forbidden`

### Test 3: USER trying to access user management (should fail)
```bash
curl -u john:user123 http://localhost:8080/api/users
```
Expected: `403 Forbidden`

### Test 4: LIBRARIAN trying to create category (should fail)
```bash
curl -u librarian:lib123 -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -d '{"name": "Test Category"}'
```
Expected: `403 Forbidden`

---

## Common Response Formats

### Success Response
```json
{
  "success": true,
  "message": "Book created successfully",
  "data": {
    "id": 1,
    "title": "Book Title",
    ...
  },
  "timestamp": "2025-11-05T10:30:00"
}
```

### Error Response
```json
{
  "success": false,
  "message": "Book not found with id: '99'",
  "timestamp": "2025-11-05T10:30:00"
}
```

### Validation Error Response
```json
{
  "success": false,
  "message": "Validation failed",
  "data": {
    "title": "Title is required",
    "isbn": "ISBN is required"
  },
  "timestamp": "2025-11-05T10:30:00"
}
```

---

## Postman Collection

If using Postman:

1. Create a new collection named "Library Management"
2. Set Authorization at collection level:
   - Type: Basic Auth
   - Username: `admin` (or change per request)
   - Password: `admin123`
3. Add environment variables:
   - `base_url`: `http://localhost:8080/api`
4. Import the endpoints above

---

## Windows PowerShell Alternative

If using Windows PowerShell instead of curl:

```powershell
# Get all books
$headers = @{
    Authorization = "Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("john:user123"))
}
Invoke-RestMethod -Uri "http://localhost:8080/api/books" -Headers $headers

# Create a book
$body = @{
    title = "Test Book"
    isbn = "978-1234567890"
    publishedYear = 2024
    totalCopies = 3
    availableCopies = 3
    authorId = 1
    categoryId = 1
} | ConvertTo-Json

$headers = @{
    Authorization = "Basic " + [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("librarian:lib123"))
    "Content-Type" = "application/json"
}
Invoke-RestMethod -Uri "http://localhost:8080/api/books" -Method Post -Headers $headers -Body $body
```

---

## Testing Workflow

**Recommended Testing Order:**

1. ✅ Start application
2. ✅ Register new user
3. ✅ Browse books as USER
4. ✅ Create books/authors as LIBRARIAN
5. ✅ Issue books as LIBRARIAN
6. ✅ Return books as LIBRARIAN
7. ✅ Manage users as ADMIN
8. ✅ Test permission restrictions
9. ✅ Check H2 console to verify data

---

**Happy Testing! 🚀**


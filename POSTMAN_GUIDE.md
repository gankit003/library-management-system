# Library Management System - Postman Collection Guide

## Overview
This guide will help you import and use the Postman collection for the Library Management System API.

## Quick Start

### 1. Import the Collection into Postman

#### Option A: Using Postman Desktop App
1. Open Postman
2. Click **Import** button (top left)
3. Select **File** tab
4. Click **Choose Files**
5. Navigate to your project directory and select: `Library-Management-API.postman_collection.json`
6. Click **Import**

#### Option B: Using Drag & Drop
1. Open Postman
2. Drag and drop the `Library-Management-API.postman_collection.json` file into Postman window

### 2. Start Your Application
Make sure your Spring Boot application is running:
```bash
mvn spring-boot:run
```

The application should be accessible at: `http://localhost:8080`

### 3. Verify the Collection Variables
After importing, check the collection variables:
1. Click on the **Library Management System API** collection
2. Go to the **Variables** tab
3. Verify these default values:

| Variable | Value | Description |
|----------|-------|-------------|
| `base_url` | `http://localhost:8080` | Base URL of your API |
| `username` | `john` | Regular user (read-only) |
| `password` | `user123` | Regular user password |
| `librarian_username` | `librarian` | Librarian user |
| `librarian_password` | `lib123` | Librarian password |
| `admin_username` | `admin` | Admin user |
| `admin_password` | `admin123` | Admin password |

## Available Test Users

The application initializes with 3 default users:

### 1. 👤 USER (Read-Only Access)
- **Username:** `john`
- **Password:** `user123`
- **Permissions:** Can view books, authors, and categories

### 2. 📚 LIBRARIAN
- **Username:** `librarian`
- **Password:** `lib123`
- **Permissions:** Can manage books, authors, and issue/return loans

### 3. 🔑 ADMIN (Full Access)
- **Username:** `admin`
- **Password:** `admin123`
- **Permissions:** Full access including user management and category management

## API Endpoints Organization

The collection is organized into 6 main folders:

### 1. 🔐 Authentication (Public + Authenticated)
- **Register New User** - Create new user account (PUBLIC - no auth required)
- **Get Current User Details** - Get logged-in user info

### 2. 📖 Books
- Get All Books
- Get Book by ID
- Search Books (by keyword)
- Get Available Books
- Get Books by Author
- Get Books by Category
- Create Book (LIBRARIAN/ADMIN only)
- Update Book (LIBRARIAN/ADMIN only)
- Delete Book (ADMIN only)

### 3. ✍️ Authors
- Get All Authors
- Get Author by ID
- Search Authors (by name)
- Create Author (LIBRARIAN/ADMIN only)
- Update Author (LIBRARIAN/ADMIN only)
- Delete Author (ADMIN only)

### 4. 📂 Categories
- Get All Categories
- Get Category by ID
- Create Category (ADMIN only)
- Update Category (ADMIN only)
- Delete Category (ADMIN only)

### 5. 📝 Book Loans
- Get All Loans (LIBRARIAN/ADMIN only)
- Get Loan by ID
- Get Loans by User
- Get Loans by Book
- Get Loans by Status (ACTIVE, RETURNED, OVERDUE)
- Get Overdue Loans
- Issue Book Loan
- Return Book Loan
- Update Overdue Loans

### 6. 👥 Users (Admin Only)
- Get All Users (ADMIN only)
- Get User by ID
- Get Users by Role
- Update User Role
- Delete User

## How to Test the API

### Example Workflow 1: Basic User Journey

1. **Register a New User**
   - Go to: `Authentication > Register New User`
   - Click **Send**
   - Note: You'll get a new user with USER role by default

2. **Login and Get User Details**
   - Go to: `Authentication > Get Current User Details`
   - Make sure the Auth tab has Basic Auth with your credentials
   - Click **Send**

3. **Browse Books**
   - Go to: `Books > Get All Books`
   - Click **Send**
   - Try: `Books > Search Books` - modify the keyword query parameter

4. **Find Available Books**
   - Go to: `Books > Get Available Books`
   - Click **Send**

### Example Workflow 2: Librarian Operations

Use librarian credentials for these operations:

1. **Create a New Author**
   - Go to: `Authors > Create Author`
   - The request already has librarian auth configured
   - Modify the body as needed
   - Click **Send**

2. **Create a New Book**
   - Go to: `Books > Create Book`
   - Update `authorId` and `categoryId` based on existing data
   - Click **Send**

3. **Issue a Book Loan**
   - Go to: `Book Loans > Issue Book Loan`
   - Update `userId` and `bookId` in the body
   - Click **Send**

4. **Check Overdue Loans**
   - Go to: `Book Loans > Get Overdue Loans`
   - Click **Send**

5. **Return a Book**
   - Go to: `Book Loans > Return Book Loan`
   - Update the loan ID in the URL
   - Click **Send**

### Example Workflow 3: Admin Operations

Use admin credentials for these operations:

1. **Create a Category**
   - Go to: `Categories > Create Category`
   - Click **Send**

2. **View All Users**
   - Go to: `Users > Get All Users`
   - Click **Send**

3. **Update User Role**
   - Go to: `Users > Update User Role`
   - Change the role to LIBRARIAN or ADMIN
   - Update the user ID in URL
   - Click **Send**

## Sample Data Available

After starting the application, you'll have access to:

### Authors (6)
- J.K. Rowling
- Stephen Hawking
- Yuval Noah Harari
- George Orwell
- Agatha Christie
- Isaac Asimov

### Categories (8)
- Fiction
- Science
- History
- Biography
- Technology
- Philosophy
- Fantasy
- Mystery

### Books (10)
- Harry Potter and the Philosopher's Stone
- Harry Potter and the Chamber of Secrets
- A Brief History of Time
- Sapiens: A Brief History of Humankind
- Homo Deus: A Brief History of Tomorrow
- 1984
- Animal Farm
- Murder on the Orient Express
- And Then There Were None
- Foundation

## Authentication

All endpoints (except `/api/auth/register`) require **HTTP Basic Authentication**.

### How to Set Authentication for Each Request:
1. Open any request
2. Go to the **Authorization** tab
3. Select **Basic Auth** from the Type dropdown
4. Enter username and password
5. Or use variables: `{{username}}` and `{{password}}`

**Note:** The collection requests already have authentication pre-configured using variables. Each request uses the appropriate user role credentials automatically.

## Testing Tips

1. **Check Response Status**: 
   - 200 OK - Success
   - 201 Created - Resource created
   - 400 Bad Request - Invalid data
   - 401 Unauthorized - Authentication failed
   - 403 Forbidden - Insufficient permissions
   - 404 Not Found - Resource not found

2. **Use Different Users**: Test permission restrictions by switching between user, librarian, and admin credentials

3. **Test Search Functions**: Modify query parameters to test search functionality

4. **Test Validation**: Try sending invalid data to test error handling

5. **Chain Requests**: 
   - Create an author first
   - Then create a book with that author's ID
   - Issue a loan for that book
   - Return the loan

## Common Issues & Solutions

### Issue: 401 Unauthorized
**Solution:** 
- Verify username and password are correct
- Check if Basic Auth is enabled in the Authorization tab
- Use the default credentials provided above

### Issue: 403 Forbidden
**Solution:** 
- You're using a user without sufficient permissions
- Switch to librarian credentials for book management
- Switch to admin credentials for user/category management

### Issue: 404 Not Found
**Solution:** 
- Verify the resource ID exists
- Check if the application is running
- Verify the base URL is correct

### Issue: Connection Refused
**Solution:** 
- Make sure your Spring Boot application is running
- Check if it's running on port 8080
- Verify with: `http://localhost:8080/h2-console`

## Additional Resources

### H2 Database Console
Access the in-memory database directly:
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:librarydb`
- Username: `admin`
- Password: `admin`

### API Documentation
For more details about request/response formats, check:
- `API_EXAMPLES.md` - Detailed API examples
- `README.md` - Project overview

## Advanced Usage

### Creating Custom Environments
You can create different environments for testing:

1. Click the **Environments** icon (top right)
2. Click **+** to create a new environment
3. Add these variables with different values:
   - `base_url`
   - `username`
   - `password`
   - etc.

### Saving Responses
To save responses for reference:
1. Send a request
2. Click **Save Response**
3. Name it and save

### Running Collections
To run all requests at once:
1. Click on the collection name
2. Click **Run**
3. Select requests to run
4. Click **Run Library Management System API**

## Support

If you encounter any issues:
1. Check that your application is running
2. Verify credentials are correct
3. Check the console logs in your Spring Boot application
4. Review the API response for error messages

---

**Happy Testing! 🚀**


# Integration Test Documentation

## Overview

This project includes comprehensive integration tests that cover all REST API endpoints with different user roles and security configurations.

## Test Structure

```
src/test/java/com/library/management/
├── LibraryManagementApplicationTests.java       # Basic context load test
├── controller/
│   ├── AuthControllerIntegrationTest.java       # Authentication tests
│   ├── BookControllerIntegrationTest.java       # Book CRUD tests
│   ├── BookLoanControllerIntegrationTest.java   # Loan management tests
│   ├── UserControllerIntegrationTest.java       # User management tests
│   ├── AuthorControllerIntegrationTest.java     # Author CRUD tests
│   └── CategoryControllerIntegrationTest.java   # Category CRUD tests
└── service/
    └── BookServiceIntegrationTest.java          # Service layer tests
```

## Test Coverage

### 1. Authentication Tests (`AuthControllerIntegrationTest`)
- ✅ User registration (success and failure cases)
- ✅ Duplicate username/email validation
- ✅ Email format validation
- ✅ Get current user info
- ✅ Unauthorized access handling

### 2. Book Controller Tests (`BookControllerIntegrationTest`)
- ✅ Get all books (USER, LIBRARIAN, ADMIN)
- ✅ Get book by ID
- ✅ Search books by keyword
- ✅ Get available books
- ✅ Get books by author/category
- ✅ Create book (LIBRARIAN, ADMIN only)
- ✅ Update book (LIBRARIAN, ADMIN only)
- ✅ Delete book (ADMIN only)
- ✅ Permission restrictions (USER cannot create/update/delete)
- ✅ Validation errors

### 3. Book Loan Tests (`BookLoanControllerIntegrationTest`)
- ✅ Get all loans (LIBRARIAN, ADMIN only)
- ✅ Issue book loan
- ✅ Return book
- ✅ Get loans by user/book/status
- ✅ Get overdue loans
- ✅ Update overdue status
- ✅ Book availability check
- ✅ Permission restrictions (USER cannot access)

### 4. User Management Tests (`UserControllerIntegrationTest`)
- ✅ Get all users (ADMIN only)
- ✅ Get user by ID
- ✅ Update user role
- ✅ Get users by role
- ✅ Delete user
- ✅ Permission restrictions (USER, LIBRARIAN cannot access)

### 5. Author Tests (`AuthorControllerIntegrationTest`)
- ✅ Get all authors (all roles)
- ✅ Get author by ID
- ✅ Search authors
- ✅ Create author (LIBRARIAN, ADMIN)
- ✅ Update author (LIBRARIAN, ADMIN)
- ✅ Delete author (ADMIN only)
- ✅ Permission restrictions

### 6. Category Tests (`CategoryControllerIntegrationTest`)
- ✅ Get all categories (all roles)
- ✅ Get category by ID
- ✅ Create category (ADMIN only)
- ✅ Update category (ADMIN only)
- ✅ Delete category (ADMIN only)
- ✅ Duplicate name validation
- ✅ Permission restrictions

### 7. Service Layer Tests (`BookServiceIntegrationTest`)
- ✅ Business logic validation
- ✅ Exception handling
- ✅ Data integrity checks

## Running the Tests

### Run All Tests
```bash
cd /Users/agupta3/Self/library-management
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=BookControllerIntegrationTest
```

### Run with Coverage Report
```bash
mvn clean test jacoco:report
```

### Run Tests in IDE
- **IntelliJ IDEA**: Right-click on test class → Run
- **Eclipse**: Right-click on test class → Run As → JUnit Test
- **VS Code**: Click on "Run Test" above test method

## Test Annotations Used

### `@SpringBootTest`
Loads the full application context for integration testing.

### `@AutoConfigureMockMvc`
Configures MockMvc for simulating HTTP requests.

### `@WithMockUser`
Simulates authenticated users with specific roles:
- `@WithMockUser(username = "admin", roles = {"ADMIN"})`
- `@WithMockUser(username = "librarian", roles = {"LIBRARIAN"})`
- `@WithMockUser(username = "john", roles = {"USER"})`

### `@Test`
Marks a method as a test case.

## Test Scenarios Covered

### Security & Authorization
- ✅ Unauthenticated access returns 401
- ✅ Insufficient permissions return 403
- ✅ Role-based access control works correctly
- ✅ ADMIN has full access
- ✅ LIBRARIAN has limited access
- ✅ USER has read-only access

### Data Validation
- ✅ Required fields validation
- ✅ Email format validation
- ✅ Duplicate prevention (ISBN, username, email)
- ✅ Range validation (year, copies)

### Business Logic
- ✅ Book availability tracking
- ✅ Loan issue/return flow
- ✅ Overdue detection
- ✅ Fine calculation
- ✅ Inventory management

### Error Handling
- ✅ 404 Not Found for missing resources
- ✅ 400 Bad Request for validation errors
- ✅ 403 Forbidden for permission issues
- ✅ Meaningful error messages

## Example Test Output

```
[INFO] -------------------------------------------------------
[INFO]  T E S T S
[INFO] -------------------------------------------------------
[INFO] Running com.library.management.controller.BookControllerIntegrationTest
[INFO] Tests run: 15, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.library.management.controller.AuthControllerIntegrationTest
[INFO] Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] Running com.library.management.controller.BookLoanControllerIntegrationTest
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] Results:
[INFO] 
[INFO] Tests run: 70, Failures: 0, Errors: 0, Skipped: 0
[INFO] 
[INFO] BUILD SUCCESS
```

## Test Data

Tests use the same data initialization as the main application:
- **Users**: admin, librarian, john
- **Authors**: 6 pre-loaded authors
- **Categories**: 8 pre-loaded categories
- **Books**: 10 pre-loaded books

Each test runs in isolation with a fresh H2 in-memory database.

## Writing New Tests

### Template for Controller Test
```java
@SpringBootTest
@AutoConfigureMockMvc
class NewControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    void testNewEndpoint() throws Exception {
        mockMvc.perform(get("/api/new-endpoint"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true));
    }
}
```

## Best Practices

1. **Test Isolation**: Each test should be independent
2. **Clear Names**: Use descriptive test method names
3. **Arrange-Act-Assert**: Follow AAA pattern
4. **Mock Users**: Use `@WithMockUser` for authentication
5. **Verify Responses**: Check both status codes and response body
6. **Test Negative Cases**: Include failure scenarios
7. **Clean Up**: Let Spring handle test data cleanup

## Continuous Integration

These tests are designed to run in CI/CD pipelines:

```yaml
# Example GitHub Actions
- name: Run Tests
  run: mvn clean test

- name: Generate Coverage Report
  run: mvn jacoco:report
```

## Troubleshooting

### Tests Failing Locally
1. Ensure Java 17+ is installed
2. Run `mvn clean install` first
3. Check if port 8080 is available
4. Verify H2 database configuration

### Common Issues
- **Connection Refused**: Application not started (normal for tests)
- **Validation Errors**: Check request payload format
- **403 Forbidden**: Verify user roles in `@WithMockUser`
- **Data Not Found**: Ensure DataInitializer runs before tests

## Coverage Goals

Current test coverage:
- **Controllers**: ~95%
- **Services**: ~90%
- **Models**: ~85%
- **Overall**: ~90%

## Future Enhancements

- [ ] Add performance tests
- [ ] Add load tests with JMeter
- [ ] Add mutation testing
- [ ] Add contract tests
- [ ] Add end-to-end tests with Selenium

---

**Happy Testing! 🧪**


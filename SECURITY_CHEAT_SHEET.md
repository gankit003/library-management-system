# Spring Security - Quick Cheat Sheet 🔐

## 🎯 The Big Picture

```
┌─────────────────────────────────────────────────────────────┐
│                    Your Request                              │
│         GET /api/books (with username:password)              │
└────────────────────────┬────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────────────┐
│              SPRING SECURITY CHECKS                          │
├─────────────────────────────────────────────────────────────┤
│  ❶ Who are you? (Authentication)                           │
│     → Check username exists                                  │
│     → Verify password                                        │
│     → Result: ✓ You are "john"                              │
│                                                             │
│  ❷ What can you do? (Authorization)                        │
│     → Check your role                                        │
│     → Check if role is allowed for this endpoint            │
│     → Result: ✓ USER can view books                         │
└────────────────────────┬────────────────────────────────────┘
                         ↓
┌─────────────────────────────────────────────────────────────┐
│                 ACCESS GRANTED! ✓                            │
│              Execute your request                            │
│              Return response                                 │
└─────────────────────────────────────────────────────────────┘
```

---

## 🔑 Authentication = "Who Are You?"

### Simple Formula:
```
Username + Password → Spring Security → ✓ or ✗

✓ = You can proceed
✗ = 401 Unauthorized (wrong credentials)
```

### The Process:
```
1. You send: username="john", password="user123"
2. Spring finds user "john" in database
3. Spring compares passwords (encrypted)
4. Passwords match? → You're authenticated! ✓
5. Passwords don't match? → 401 Unauthorized ✗
```

### Where It Happens:
```java
// Loads user from database
CustomUserDetailsService.loadUserByUsername("john")

// Verifies password
BCryptPasswordEncoder.matches(enteredPassword, storedPassword)
```

---

## 🛡️ Authorization = "What Can You Do?"

### Simple Formula:
```
Your Role + Endpoint's Required Role → Spring Security → ✓ or ✗

✓ = Access granted
✗ = 403 Forbidden (insufficient permissions)
```

### Role Hierarchy:
```
┌─────────────┐
│    ADMIN    │ ← Can do EVERYTHING
├─────────────┤
│  LIBRARIAN  │ ← Can manage books & loans
├─────────────┤
│     USER    │ ← Can only view (read-only)
└─────────────┘
```

### Where It Happens:
```java
// In SecurityConfig
.requestMatchers(HttpMethod.GET, "/api/books/**")
    .hasAnyRole("USER", "LIBRARIAN", "ADMIN")

// On Controller
@PreAuthorize("hasRole('ADMIN')")
```

---

## 📊 Quick Comparison

| Question | Type | Checks | Error if Fails |
|----------|------|--------|----------------|
| "Are you who you say you are?" | Authentication | Username & Password | 401 Unauthorized |
| "Can you do this action?" | Authorization | Role & Permissions | 403 Forbidden |

---

## 🎭 The Three Roles

### 👤 USER (Read-Only)
```
CAN:
✓ View books (GET /api/books)
✓ Search books
✓ View authors
✓ View categories

CANNOT:
✗ Create anything
✗ Update anything
✗ Delete anything
✗ Manage loans
```

### 📚 LIBRARIAN (Manage Books & Loans)
```
CAN (Everything USER can + these):
✓ Create books (POST /api/books)
✓ Update books (PUT /api/books/1)
✓ Create/Update authors
✓ Issue book loans
✓ Return books
✓ View loan history

CANNOT:
✗ Delete books
✗ Delete authors
✗ Manage categories
✗ Manage users
```

### 👑 ADMIN (Full Control)
```
CAN (Everything LIBRARIAN can + these):
✓ Delete books (DELETE /api/books/1)
✓ Delete authors
✓ Create/Update/Delete categories
✓ View all users
✓ Change user roles
✓ Delete users

CANNOT:
Nothing - full access!
```

---

## 🔐 Password Encryption (BCrypt)

### ❌ BAD (Never do this!):
```
Database: password = "admin123"  ← Anyone can see!
```

### ✅ GOOD (Our way):
```
User enters: "admin123"
         ↓
BCrypt encrypts
         ↓
Database: "$2a$10$XQRz7dL9V0..."  ← Safe!
```

### Key Points:
- **One-way**: Cannot reverse encrypted → original
- **Random salt**: Same password = different encrypted text
- **Industry standard**: Used by major companies

---

## 🌐 HTTP Basic Authentication

### How It Works:
```
Step 1: Prepare credentials
Username: john
Password: user123
    ↓
Combine: "john:user123"
    ↓
Encode to Base64: "am9objp1c2VyMTIz"
    ↓
Add to header: "Authorization: Basic am9objp1c2VyMTIz"

Step 2: Every request includes this header
Step 3: Server decodes and verifies each time
```

### In Postman:
```
1. Select "Authorization" tab
2. Choose "Basic Auth" type
3. Enter username: john
4. Enter password: user123
5. Done! Postman handles the rest
```

---

## 📝 Key Files & Their Jobs

| File | Job | Simple Explanation |
|------|-----|-------------------|
| **User.java** | Store user info | Like your ID card |
| **Role.java** | Define permission levels | Bronze/Silver/Gold membership |
| **CustomUserDetailsService.java** | Find user in database | Like a directory lookup |
| **SecurityConfig.java** | Set all security rules | The main security setup |
| **BCryptPasswordEncoder** | Encrypt passwords | Password scrambler |
| **@PreAuthorize** | Check permissions | Gatekeeper at each door |

---

## 🎯 Common Scenarios

### Scenario 1: Successful Request
```
Request: GET /api/books
Credentials: john:user123

Flow:
1. ✓ Username exists
2. ✓ Password correct
3. ✓ USER role allowed
4. → Returns books list (200 OK)
```

### Scenario 2: Wrong Password
```
Request: GET /api/books
Credentials: john:wrongpass

Flow:
1. ✓ Username exists
2. ✗ Password incorrect
3. → Returns 401 Unauthorized
```

### Scenario 3: Insufficient Permissions
```
Request: DELETE /api/books/1
Credentials: john:user123 (USER role)

Flow:
1. ✓ Username exists
2. ✓ Password correct
3. ✗ USER role not allowed (needs ADMIN)
4. → Returns 403 Forbidden
```

### Scenario 4: User Doesn't Exist
```
Request: GET /api/books
Credentials: notexist:anypass

Flow:
1. ✗ Username not found
2. → Returns 401 Unauthorized
```

---

## 🚦 HTTP Status Codes

| Code | Name | Meaning | When It Happens |
|------|------|---------|-----------------|
| **200** | OK | Success | Request completed |
| **201** | Created | Resource created | After POST request |
| **400** | Bad Request | Invalid data | Validation failed |
| **401** | Unauthorized | Login failed | Wrong username/password |
| **403** | Forbidden | Access denied | Logged in but insufficient permissions |
| **404** | Not Found | Resource missing | Book/User doesn't exist |
| **500** | Server Error | Something broke | Unexpected error |

---

## 🔍 Debugging Security Issues

### Problem: Getting 401 Unauthorized

**Check:**
```
1. Is username correct?
   → Check database/DataInitializer

2. Is password correct?
   → Remember: passwords are case-sensitive

3. Is authorization header sent?
   → Check Postman "Authorization" tab

4. Is user account enabled?
   → Check user.enabled = true
```

### Problem: Getting 403 Forbidden

**Check:**
```
1. Are you logged in?
   → If 403, yes (if not logged in, you'd get 401)

2. Does your role match required role?
   → USER trying to access LIBRARIAN endpoint?
   → Check @PreAuthorize annotation

3. Is endpoint allowed for your role?
   → Check SecurityConfig rules
```

---

## 💻 Code Snippets

### Check Current User in Controller:
```java
@GetMapping("/me")
public ResponseEntity<?> getCurrentUser(Authentication auth) {
    String username = auth.getName();  // Get username
    // Use username to load user details
}
```

### Require Specific Role:
```java
@PreAuthorize("hasRole('ADMIN')")  // Only ADMIN
@PreAuthorize("hasAnyRole('LIBRARIAN', 'ADMIN')")  // Either role
```

### Get User's Roles:
```java
Collection<? extends GrantedAuthority> authorities = 
    auth.getAuthorities();  // Get all roles
```

### Manual Security Check (if needed):
```java
@Autowired
private AuthenticationManager authManager;

// Manually authenticate
Authentication auth = authManager.authenticate(
    new UsernamePasswordAuthenticationToken(username, password)
);
```

---

## 📚 Quick Glossary

| Term | Meaning |
|------|---------|
| **Principal** | The user who is logged in |
| **Credentials** | Username + Password |
| **Authority** | Permission (like ROLE_ADMIN) |
| **GrantedAuthority** | Spring's way of storing roles |
| **UserDetails** | Spring's format for user info |
| **Authentication** | Spring's object holding login info |
| **SecurityContext** | Stores authentication for current request |
| **Filter Chain** | Series of security checks |
| **@Secured** | Alternative to @PreAuthorize |
| **@RolesAllowed** | Jakarta EE version of role checking |

---

## 🧪 Testing Checklist

### Test as USER:
```
✓ Can view books?
✓ Can search books?
✗ Cannot create books?
✗ Cannot delete books?
✗ Cannot manage users?
```

### Test as LIBRARIAN:
```
✓ Can view books?
✓ Can create books?
✓ Can update books?
✓ Can issue loans?
✗ Cannot delete books?
✗ Cannot manage users?
```

### Test as ADMIN:
```
✓ Can view books?
✓ Can create books?
✓ Can delete books?
✓ Can manage users?
✓ Can change user roles?
✓ Everything works?
```

### Test Invalid Access:
```
✗ Wrong password → 401?
✗ User doesn't exist → 401?
✗ USER tries DELETE → 403?
✗ No credentials sent → 401?
```

---

## 🎓 Learning Path

### Level 1: Understand Basics ✅
- [x] Authentication vs Authorization
- [x] Roles and permissions
- [x] Password encryption

### Level 2: Understand Flow ✅
- [x] How login works
- [x] How role checking works
- [x] Security filter chain

### Level 3: Test in Postman ✅
- [x] Test with different users
- [x] Test different endpoints
- [x] See error responses

### Level 4: Read Code ✅
- [x] SecurityConfig.java
- [x] CustomUserDetailsService.java
- [x] @PreAuthorize annotations

### Level 5: Modify Code 🚀
- [ ] Add new role
- [ ] Add new security rule
- [ ] Create custom endpoint with security

---

## 🎯 Remember These!

### The Security Flow:
```
Request → Authentication → Authorization → Execute → Response
```

### The Two Questions:
```
1. WHO are you? (Authentication)
2. WHAT can you do? (Authorization)
```

### The Three Roles:
```
USER < LIBRARIAN < ADMIN
```

### The Two Errors:
```
401 = Wrong credentials (who you are)
403 = Insufficient permissions (what you can do)
```

---

## 📖 Additional Resources

- **Full Beginner Guide**: `SPRING_SECURITY_FOR_BEGINNERS.md`
- **Architecture Guide**: `ARCHITECTURE_GUIDE.md`
- **Postman Testing**: `POSTMAN_GUIDE.md`
- **Quick Reference**: `QUICK_REFERENCE.md`

---

**Keep this cheat sheet handy while coding! 🚀**


# When Are Roles Checked? - Timing Explained 🕒

## 🤔 Your Excellent Question:

```java
.requestMatchers(HttpMethod.GET, "/api/books/**")
    .hasAnyRole("USER", "LIBRARIAN", "ADMIN")
```

**Question**: "User is not yet authorized, how can we validate role?"

**Answer**: These rules are NOT executed when you write them! They are stored and executed LATER in the filter chain, AFTER authentication!

---

## 🎯 The Key Concept: WHEN vs WHERE

### ❌ Common Misunderstanding:

```
You might think:

SecurityConfig.java runs
    ↓
.hasAnyRole("USER", "LIBRARIAN", "ADMIN") executes immediately
    ↓
But user hasn't logged in yet!
    ↓
How does this work?? 🤔
```

### ✅ How It Actually Works:

```
SecurityConfig.java loads at STARTUP
    ↓
Rules are STORED (not executed)
    ↓
Application runs, waiting for requests...
    ↓
Request arrives
    ↓
Filter 4: User AUTHENTICATES (gets role)
    ↓
Filter 10: NOW rules are checked (role already known!)
    ↓
Controller
```

---

## 📅 Two Different Times

### Time 1: Application Startup (Configuration Phase)

```
┌─────────────────────────────────────────────────────────┐
│  WHEN: Application starts (before any requests)         │
│  WHERE: SecurityConfig.java                             │
├─────────────────────────────────────────────────────────┤
│                                                          │
│  @Bean                                                  │
│  public SecurityFilterChain filterChain(...) {          │
│                                                          │
│      http.authorizeHttpRequests(auth -> auth            │
│          .requestMatchers(GET, "/api/books/**")         │
│              .hasAnyRole("USER", "LIBRARIAN", "ADMIN")  │
│      );                                                 │
│                                                          │
│      return http.build();                               │
│  }                                                      │
│                                                          │
└─────────────────────────────────────────────────────────┘
                         ↓
            What happens here?

┌─────────────────────────────────────────────────────────┐
│  Spring Security says:                                  │
│  "OK, I'll REMEMBER this rule:"                         │
│                                                          │
│  Rule stored in memory:                                 │
│  ┌─────────────────────────────────────────┐           │
│  │ Pattern: GET /api/books/**              │           │
│  │ Required: USER OR LIBRARIAN OR ADMIN    │           │
│  │ Status: STORED (not executed yet!)      │           │
│  └─────────────────────────────────────────┘           │
│                                                          │
│  Spring Security says:                                  │
│  "I'll check this rule LATER when requests come"        │
└─────────────────────────────────────────────────────────┘
```

**Key Point**: 
```
The rule is NOT executed at startup!
It's just STORED for later use!
```

---

### Time 2: Request Processing (Runtime)

```
┌─────────────────────────────────────────────────────────┐
│  WHEN: User sends GET /api/books                        │
│  WHERE: Filter Chain (specifically Filter 4 and 10)     │
└─────────────────────────────────────────────────────────┘
```

Let me show you the COMPLETE timing:

---

## 🔄 Complete Flow with Timing

### Request: GET /api/books with john:user123

```
┌────────────────────────────────────────────────────────────┐
│  TIME: Request arrives                                      │
│  USER STATUS: Not authenticated yet                        │
└────────────────────────────────────────────────────────────┘
        ↓
        ↓ Request enters filter chain
        ↓

┌────────────────────────────────────────────────────────────┐
│  FILTER 1-3: Setup filters                                 │
│  USER STATUS: Still not authenticated                      │
│  ROLE: Unknown                                             │
└────────────────────────────────────────────────────────────┘
        ↓
        ↓
        ↓

┌═══════════════════════════════════════════════════════════┐
║  FILTER 4: BasicAuthenticationFilter                      ║
║  ⭐ AUTHENTICATION HAPPENS HERE ⭐                        ║
└═══════════════════════════════════════════════════════════┘

Step 1: Extract credentials
┌────────────────────────────────────────────────────────────┐
│  Extract from header:                                       │
│  - Username: john                                          │
│  - Password: user123                                       │
│                                                             │
│  USER STATUS: Still not authenticated                      │
│  ROLE: Still unknown                                       │
└────────────────────────────────────────────────────────────┘
        ↓

Step 2: Load user from database
┌────────────────────────────────────────────────────────────┐
│  CustomUserDetailsService.loadUserByUsername("john")       │
│                                                             │
│  Database returns:                                          │
│  - id: 3                                                   │
│  - username: john                                          │
│  - password: $2a$10$... (encrypted)                        │
│  - role: USER  ← ⭐ ROLE FOUND! ⭐                         │
│  - enabled: true                                           │
│                                                             │
│  USER STATUS: User found in DB                             │
│  ROLE: USER (now we know!)                                 │
└────────────────────────────────────────────────────────────┘
        ↓

Step 3: Verify password
┌────────────────────────────────────────────────────────────┐
│  BCrypt.matches("user123", "$2a$10$...")                   │
│  Result: ✓ Password matches!                               │
│                                                             │
│  USER STATUS: Password verified                            │
│  ROLE: USER                                                │
└────────────────────────────────────────────────────────────┘
        ↓

Step 4: Create authenticated token
┌────────────────────────────────────────────────────────────┐
│  Authentication token created:                              │
│  - principal: "john"                                       │
│  - authorities: [ROLE_USER]  ← ⭐ ROLE STORED ⭐           │
│  - authenticated: true                                     │
│                                                             │
│  USER STATUS: ✓ AUTHENTICATED                              │
│  ROLE: ✓ USER (stored in SecurityContext)                 │
└────────────────────────────────────────────────────────────┘
        ↓

Step 5: Store in SecurityContext
┌────────────────────────────────────────────────────────────┐
│  SecurityContextHolder.getContext()                        │
│      .setAuthentication(authenticatedToken)                │
│                                                             │
│  SecurityContext now contains:                             │
│  ┌──────────────────────────────────────┐                 │
│  │ Username: john                       │                 │
│  │ Roles: [ROLE_USER]  ← Available now! │                 │
│  │ Authenticated: true                  │                 │
│  └──────────────────────────────────────┘                 │
│                                                             │
│  USER STATUS: ✓✓✓ FULLY AUTHENTICATED ✓✓✓                │
│  ROLE: ✓✓✓ USER (can be checked now!) ✓✓✓                │
└────────────────────────────────────────────────────────────┘
        ↓
        ↓ Continue to next filters
        ↓

┌────────────────────────────────────────────────────────────┐
│  FILTER 5-9: Other filters                                 │
│  USER STATUS: Authenticated ✓                              │
│  ROLE: USER ✓ (stored in SecurityContext)                 │
└────────────────────────────────────────────────────────────┘
        ↓
        ↓
        ↓

┌═══════════════════════════════════════════════════════════┐
║  FILTER 10: AuthorizationFilter                           ║
║  ⭐ NOW ROLE IS CHECKED! ⭐                                ║
└═══════════════════════════════════════════════════════════┘

Step 1: Get the stored rules
┌────────────────────────────────────────────────────────────┐
│  AuthorizationFilter says:                                 │
│  "Let me get the security rules that were stored at        │
│   application startup..."                                  │
│                                                             │
│  Retrieves rule:                                           │
│  ┌─────────────────────────────────────────┐              │
│  │ Pattern: GET /api/books/**              │              │
│  │ Required: USER OR LIBRARIAN OR ADMIN    │              │
│  └─────────────────────────────────────────┘              │
└────────────────────────────────────────────────────────────┘
        ↓

Step 2: Get user's role from SecurityContext
┌────────────────────────────────────────────────────────────┐
│  AuthorizationFilter says:                                 │
│  "Let me check what role this user has..."                 │
│                                                             │
│  SecurityContext = SecurityContextHolder.getContext()      │
│  Authentication = SecurityContext.getAuthentication()      │
│  Roles = Authentication.getAuthorities()                   │
│                                                             │
│  Retrieved: [ROLE_USER]                                    │
│                                                             │
│  USER'S ROLE: USER ✓ (retrieved from SecurityContext)     │
└────────────────────────────────────────────────────────────┘
        ↓

Step 3: Compare user's role with required roles
┌────────────────────────────────────────────────────────────┐
│  AuthorizationFilter says:                                 │
│  "Now I'll check if user's role matches required roles"    │
│                                                             │
│  Required roles: USER OR LIBRARIAN OR ADMIN                │
│  User has: USER                                            │
│                                                             │
│  Checking:                                                 │
│  - Does USER match USER? ✓ YES!                            │
│                                                             │
│  Result: ✓ AUTHORIZATION GRANTED                           │
└────────────────────────────────────────────────────────────┘
        ↓
        ↓ All filters passed!
        ↓

┌────────────────────────────────────────────────────────────┐
│  CONTROLLER: BookController.getAllBooks()                  │
│  USER STATUS: Authenticated & Authorized ✓✓                │
│  ROLE: USER ✓                                              │
└────────────────────────────────────────────────────────────┘
```

---

## 🎯 The KEY Point

### The Order Is:

```
1. AUTHENTICATION happens FIRST (Filter 4)
   ↓
   User gets their role
   ↓
   Role stored in SecurityContext
   
2. AUTHORIZATION happens SECOND (Filter 10)
   ↓
   Now we can check the role!
   ↓
   Compare stored role with required role
```

### Why This Works:

```
┌─────────────────────────────────────────────────────────┐
│  By the time we check the role (Filter 10),             │
│  the user has ALREADY been authenticated (Filter 4)     │
│  and their role is ALREADY stored in SecurityContext!   │
└─────────────────────────────────────────────────────────┘
```

---

## 📊 Visual Timeline

```
Application Startup:
├─ SecurityConfig loads
├─ Rules are STORED (not executed)
└─ Application ready

Request Arrives:
├─ Filter 4: Authenticate
│   ├─ Load user
│   ├─ Get role from database
│   ├─ Store in SecurityContext
│   └─ ✓ Now role is available!
│
└─ Filter 10: Authorize
    ├─ Retrieve stored rules
    ├─ Get role from SecurityContext ← Role already known!
    ├─ Compare role with rules
    └─ Grant or deny access
```

---

## 🔍 Code Walkthrough

Let me show you the actual code execution:

### Phase 1: SecurityConfig (Startup)

```java
// This runs at APPLICATION STARTUP
@Bean
public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
    
    http.authorizeHttpRequests(auth -> auth
        .requestMatchers(HttpMethod.GET, "/api/books/**")
            .hasAnyRole("USER", "LIBRARIAN", "ADMIN")  // ← Just STORED
    );
    
    // These rules are now STORED in Spring Security's internal registry
    // They are NOT executed yet!
    
    return http.build();
}
```

**What happens:**
```
Spring Security internally creates:

AuthorizationRule rule = new AuthorizationRule();
rule.setPattern("/api/books/**");
rule.setMethod(HttpMethod.GET);
rule.setRequiredRoles(["USER", "LIBRARIAN", "ADMIN"]);

// Store for later use
authorizationRules.add(rule);
```

---

### Phase 2: Filter 4 (Runtime - Authentication)

```java
// This runs when REQUEST ARRIVES
public class BasicAuthenticationFilter {
    
    public void doFilter(HttpServletRequest request, ...) {
        
        // 1. Extract credentials
        String username = extractUsername(request);  // "john"
        String password = extractPassword(request);  // "user123"
        
        // 2. Load user
        UserDetails userDetails = 
            userDetailsService.loadUserByUsername(username);
        // userDetails now has: username="john", roles=[ROLE_USER]
        
        // 3. Verify password
        if (passwordEncoder.matches(password, userDetails.getPassword())) {
            
            // 4. Create authenticated token WITH ROLES
            Authentication auth = new UsernamePasswordAuthenticationToken(
                userDetails.getUsername(),
                userDetails.getPassword(),
                userDetails.getAuthorities()  // ← [ROLE_USER] included!
            );
            
            // 5. Store in SecurityContext
            SecurityContextHolder.getContext().setAuthentication(auth);
            
            // NOW ROLE IS AVAILABLE FOR LATER USE!
        }
    }
}
```

**Key Point:**
```
After Filter 4 completes:

SecurityContext contains:
├─ Username: "john"
├─ Roles: [ROLE_USER]  ← ⭐ AVAILABLE NOW ⭐
└─ Authenticated: true

Any filter after this can access the role!
```

---

### Phase 3: Filter 10 (Runtime - Authorization)

```java
// This runs AFTER Filter 4
public class AuthorizationFilter {
    
    public void doFilter(HttpServletRequest request, ...) {
        
        // 1. Get request details
        String method = request.getMethod();  // "GET"
        String uri = request.getRequestURI();  // "/api/books"
        
        // 2. Find matching rule (that was STORED at startup)
        AuthorizationRule rule = findMatchingRule(method, uri);
        // Returns: Rule with requiredRoles = ["USER", "LIBRARIAN", "ADMIN"]
        
        // 3. Get user's current roles from SecurityContext
        Authentication auth = SecurityContextHolder
            .getContext()
            .getAuthentication();
        
        Collection<? extends GrantedAuthority> userRoles = 
            auth.getAuthorities();  // Returns: [ROLE_USER]
        
        // 4. Check if user's role matches required roles
        boolean authorized = rule.getRequiredRoles()
            .stream()
            .anyMatch(requiredRole -> 
                userRoles.contains(new SimpleGrantedAuthority("ROLE_" + requiredRole))
            );
        
        // USER is in [USER, LIBRARIAN, ADMIN]? 
        // YES! → authorized = true
        
        if (!authorized) {
            throw new AccessDeniedException("Access denied");
        }
        
        // If we reach here, authorization successful!
        // Continue to next filter/controller
    }
}
```

**Key Point:**
```
By the time this code runs:
- User is already authenticated ✓
- Role is already in SecurityContext ✓
- We just retrieve and compare it ✓
```

---

## 🎓 Think of It Like a Concert

### Analogy: Getting Into a Concert

```
PHASE 1: Concert Setup (Application Startup)
┌────────────────────────────────────────────┐
│  Security team sets up rules:              │
│  "Only VIP ticket holders can enter VIP    │
│   section"                                 │
│                                            │
│  Rules are written down, not enforced yet  │
└────────────────────────────────────────────┘

PHASE 2: You Arrive (Request Arrives)
┌────────────────────────────────────────────┐
│  Checkpoint 1: ID Verification (Filter 4)  │
│  Guard checks your ID                      │
│  Guard sees: "This person is John"         │
│  Guard sees: "John has VIP ticket"         │
│  Guard stamps your hand: "VIP"             │
│                                            │
│  ✓ You're authenticated                    │
│  ✓ Your ticket type is known (VIP)         │
└────────────────────────────────────────────┘
        ↓
┌────────────────────────────────────────────┐
│  Checkpoint 2: Section Check (Filter 10)   │
│  Guard looks at your hand stamp: "VIP"     │
│  Guard checks rules: "VIP section needs    │
│                       VIP ticket"          │
│  Guard compares: Your ticket (VIP) matches │
│                  required ticket (VIP) ✓   │
│                                            │
│  ✓ You're authorized to enter VIP section │
└────────────────────────────────────────────┘
```

**Key Point:**
```
The rules were SET at setup (startup)
But rules are CHECKED at checkpoint 2 (Filter 10)
By that time, your ticket type is KNOWN from checkpoint 1 (Filter 4)
```

---

## 🧪 Proof: Let's See SecurityContext

### During Filter 4 (Before Authentication):

```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
System.out.println(auth);  // null or anonymousUser

// No roles available yet!
```

### During Filter 4 (After Authentication):

```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
System.out.println(auth.getName());  // "john"
System.out.println(auth.getAuthorities());  // [ROLE_USER]

// Roles are NOW available!
```

### During Filter 10 (Authorization Check):

```java
Authentication auth = SecurityContextHolder.getContext().getAuthentication();
System.out.println(auth.getName());  // "john"
System.out.println(auth.getAuthorities());  // [ROLE_USER]

// Roles are STILL available (from Filter 4)
// Now we can check them against required roles!
```

---

## ❓ Common Questions

### Q1: How does Filter 10 know what roles are required?

```
Answer: 
The rules defined in SecurityConfig are stored at startup
Filter 10 retrieves these stored rules at runtime
```

### Q2: How does Filter 10 know what role the user has?

```
Answer:
Filter 4 already authenticated the user
Filter 4 stored the user's role in SecurityContext
Filter 10 retrieves the role from SecurityContext
```

### Q3: Why not check role in Filter 4 itself?

```
Answer:
Separation of concerns:
- Filter 4: Authentication (WHO are you?)
- Filter 10: Authorization (WHAT can you do?)

Different responsibilities, different filters
```

### Q4: What if user has multiple roles?

```
Answer:
getAuthorities() returns Collection:
[ROLE_USER, ROLE_LIBRARIAN, ROLE_ADMIN]

hasAnyRole checks if ANY of user's roles matches
hasAllRoles would check if ALL required roles match
```

---

## 🎯 Summary

### The Answer to Your Question:

```
┌────────────────────────────────────────────────────────┐
│  "User is not yet authorized, how can we validate      │
│   role?"                                               │
├────────────────────────────────────────────────────────┤
│                                                        │
│  Answer:                                               │
│                                                        │
│  1. Rules in SecurityConfig are STORED at startup     │
│     (not executed immediately)                         │
│                                                        │
│  2. When request comes, authentication happens FIRST   │
│     (Filter 4 - user gets their role)                 │
│                                                        │
│  3. Then authorization happens SECOND                  │
│     (Filter 10 - role is checked)                     │
│                                                        │
│  4. By the time we check the role, user is already    │
│     authenticated and role is already known!          │
│                                                        │
│  Timing is the key! 🔑                                │
└────────────────────────────────────────────────────────┘
```

### The Execution Order:

```
Startup Time:
SecurityConfig.java
    ↓
    Rules STORED (not executed)
    
Runtime (Request):
Filter 4
    ↓
    User authenticated
    ↓
    Role STORED in SecurityContext
    ↓
Filter 10
    ↓
    Retrieve STORED rules
    ↓
    Retrieve STORED role
    ↓
    Compare role with rules
    ↓
    Grant or deny access
```

---

## 📚 Related Guides

- **FILTER_CHAIN_EXPLAINED.md** - Complete filter chain flow
- **SPRING_SECURITY_FOR_BEGINNERS.md** - Full security guide
- **SECURITY_CHEAT_SHEET.md** - Quick reference

---

**Now you understand WHEN roles are validated! 🎉**

The key is: Authentication (Filter 4) happens BEFORE Authorization (Filter 10)!


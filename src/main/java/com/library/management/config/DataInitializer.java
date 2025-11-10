package com.library.management.config;

import com.library.management.model.*;
import com.library.management.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {
    
    private final UserRepository userRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookRepository bookRepository;
    private final PasswordEncoder passwordEncoder;
    
    @Override
    public void run(String... args) {
        log.info("Initializing application data...");
        
        // Create Users with different roles
        createUsers();
        
        // Create Categories
        createCategories();
        
        // Create Authors
        createAuthors();
        
        // Create Books
        createBooks();
        
        log.info("Data initialization completed!");
        printLoginCredentials();
    }
    
    private void createUsers() {
        // Admin user
        User admin = new User();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setEmail("admin@library.com");
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);
        userRepository.save(admin);
        
        // Librarian user
        User librarian = new User();
        librarian.setUsername("librarian");
        librarian.setPassword(passwordEncoder.encode("lib123"));
        librarian.setEmail("librarian@library.com");
        librarian.setRole(Role.LIBRARIAN);
        librarian.setEnabled(true);
        userRepository.save(librarian);
        
        // Regular user (read-only)
        User user = new User();
        user.setUsername("john");
        user.setPassword(passwordEncoder.encode("user123"));
        user.setEmail("john@library.com");
        user.setRole(Role.USER);
        user.setEnabled(true);
        userRepository.save(user);
        
        log.info("Created {} users", userRepository.count());
    }
    
    private void createCategories() {
        categoryRepository.save(new Category("Fiction", "Fictional works including novels and short stories"));
        categoryRepository.save(new Category("Science", "Scientific literature and research"));
        categoryRepository.save(new Category("History", "Historical books and documentaries"));
        categoryRepository.save(new Category("Biography", "Biographies and autobiographies"));
        categoryRepository.save(new Category("Technology", "Technology and computer science books"));
        categoryRepository.save(new Category("Philosophy", "Philosophical works and essays"));
        categoryRepository.save(new Category("Fantasy", "Fantasy and magical realism"));
        categoryRepository.save(new Category("Mystery", "Mystery and thriller novels"));
        
        log.info("Created {} categories", categoryRepository.count());
    }
    
    private void createAuthors() {
        authorRepository.save(new Author(
                "J.K. Rowling",
                "British author, best known for the Harry Potter series",
                LocalDate.of(1965, 7, 31),
                "British"
        ));
        
        authorRepository.save(new Author(
                "Stephen Hawking",
                "Theoretical physicist and cosmologist",
                LocalDate.of(1942, 1, 8),
                "British"
        ));
        
        authorRepository.save(new Author(
                "Yuval Noah Harari",
                "Israeli historian and author",
                LocalDate.of(1976, 2, 24),
                "Israeli"
        ));
        
        authorRepository.save(new Author(
                "George Orwell",
                "English novelist and essayist",
                LocalDate.of(1903, 6, 25),
                "British"
        ));
        
        authorRepository.save(new Author(
                "Agatha Christie",
                "English writer known for detective novels",
                LocalDate.of(1890, 9, 15),
                "British"
        ));
        
        authorRepository.save(new Author(
                "Isaac Asimov",
                "American writer and professor of biochemistry",
                LocalDate.of(1920, 1, 2),
                "American"
        ));
        
        log.info("Created {} authors", authorRepository.count());
    }
    
    private void createBooks() {
        Author rowling = authorRepository.findByName("J.K. Rowling").orElseThrow();
        Author hawking = authorRepository.findByName("Stephen Hawking").orElseThrow();
        Author harari = authorRepository.findByName("Yuval Noah Harari").orElseThrow();
        Author orwell = authorRepository.findByName("George Orwell").orElseThrow();
        Author christie = authorRepository.findByName("Agatha Christie").orElseThrow();
        Author asimov = authorRepository.findByName("Isaac Asimov").orElseThrow();
        
        Category fiction = categoryRepository.findByName("Fiction").orElseThrow();
        Category science = categoryRepository.findByName("Science").orElseThrow();
        Category history = categoryRepository.findByName("History").orElseThrow();
        Category fantasy = categoryRepository.findByName("Fantasy").orElseThrow();
        Category mystery = categoryRepository.findByName("Mystery").orElseThrow();
        
        // Harry Potter series
        createBook("Harry Potter and the Philosopher's Stone", "978-0747532699", 
                "The first novel in the Harry Potter series", 1997, "Bloomsbury", 
                5, 5, rowling, fantasy);
        
        createBook("Harry Potter and the Chamber of Secrets", "978-0747538493",
                "The second novel in the Harry Potter series", 1998, "Bloomsbury",
                3, 3, rowling, fantasy);
        
        // Science books
        createBook("A Brief History of Time", "978-0553380163",
                "Landmark volume in science writing", 1988, "Bantam Books",
                4, 2, hawking, science);
        
        // History books
        createBook("Sapiens: A Brief History of Humankind", "978-0062316097",
                "Account of the history of humanity", 2011, "Harper",
                6, 4, harari, history);
        
        createBook("Homo Deus: A Brief History of Tomorrow", "978-0062464347",
                "Explores the projects, dreams and nightmares", 2015, "Harper",
                4, 3, harari, history);
        
        // Classic fiction
        createBook("1984", "978-0451524935",
                "Dystopian social science fiction novel", 1949, "Secker & Warburg",
                8, 6, orwell, fiction);
        
        createBook("Animal Farm", "978-0451526342",
                "Allegorical novella reflecting events leading up to Russian Revolution", 
                1945, "Secker & Warburg", 5, 4, orwell, fiction);
        
        // Mystery
        createBook("Murder on the Orient Express", "978-0062693662",
                "Detective novel featuring Hercule Poirot", 1934, "Collins Crime Club",
                4, 2, christie, mystery);
        
        createBook("And Then There Were None", "978-0062073488",
                "Mystery novel about ten strangers", 1939, "Collins Crime Club",
                3, 1, christie, mystery);
        
        // Science Fiction
        createBook("Foundation", "978-0553293357",
                "First novel in the Foundation series", 1951, "Gnome Press",
                5, 3, asimov, fiction);
        
        log.info("Created {} books", bookRepository.count());
    }
    
    private void createBook(String title, String isbn, String description, 
                          int publishedYear, String publisher, 
                          int totalCopies, int availableCopies,
                          Author author, Category category) {
        Book book = new Book();
        book.setTitle(title);
        book.setIsbn(isbn);
        book.setDescription(description);
        book.setPublishedYear(publishedYear);
        book.setPublisher(publisher);
        book.setTotalCopies(totalCopies);
        book.setAvailableCopies(availableCopies);
        book.setAuthor(author);
        book.setCategory(category);
        bookRepository.save(book);
    }
    
    private void printLoginCredentials() {
        System.out.println("\n" + "=".repeat(80));
        System.out.println("TEST USER CREDENTIALS");
        System.out.println("=".repeat(80));
        System.out.println("\n1. ADMIN (Full Access):");
        System.out.println("   Username: admin");
        System.out.println("   Password: admin123");
        System.out.println("\n2. LIBRARIAN (Can manage books and loans):");
        System.out.println("   Username: librarian");
        System.out.println("   Password: lib123");
        System.out.println("\n3. USER (Read-only access):");
        System.out.println("   Username: john");
        System.out.println("   Password: user123");
        System.out.println("\n" + "=".repeat(80));
        System.out.println("API Base URL: http://localhost:8080/api");
        System.out.println("H2 Console: http://localhost:8080/h2-console");
        System.out.println("  JDBC URL: jdbc:h2:mem:librarydb");
        System.out.println("  Username: admin");
        System.out.println("  Password: admin");
        System.out.println("=".repeat(80) + "\n");
    }
}


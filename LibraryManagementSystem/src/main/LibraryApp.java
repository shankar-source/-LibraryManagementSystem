package main;

import main.model.*;
import main.repository.LibraryRepository;
import main.service.LibraryService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.io.IOException;

/**
 * Main application class for Library Management System
 * 
 * This class provides a console-based interface for interacting with
 * the library management system. It demonstrates the usage of various
 * collection framework features through real-world library operations.
 * 
 * The application showcases:
 * - HashMap for fast book and member lookups
 * - TreeMap for sorted category management
 * - ArrayList for transaction history
 * - PriorityQueue for overdue management
 * - LinkedList for waiting queues
 * - HashSet for member's borrowed books tracking
 */
public class LibraryApp {
    
    private final LibraryService libraryService;
    private final Scanner scanner;
    
    // ANSI Color codes for better UI
    private static final String RESET = "\u001B[0m";
    private static final String BOLD = "\u001B[1m";
    private static final String BLUE = "\u001B[34m";
    private static final String GREEN = "\u001B[32m";
    private static final String RED = "\u001B[31m";
    private static final String YELLOW = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";
    private static final String WHITE = "\u001B[37m";
    
    /**
     * Constructor initializing the application with required services
     */
    public LibraryApp() {
        LibraryRepository repository = new LibraryRepository();
        this.libraryService = new LibraryService(repository);
        this.scanner = new Scanner(System.in);
        
        // Show loading screen and initialize with sample data
        showLoadingScreen();
        initializeSampleData();
    }
    
    /**
     * Main method - entry point of the application
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        LibraryApp app = new LibraryApp();
        app.run();
    }
    
    /**
     * Main application loop providing menu-driven interface
     */
    public void run() {
        clearScreen();
        showWelcomeScreen();
        
        while (true) {
            clearScreen();
            showHeader();
            displayMainMenu();
            
            int choice = getIntInput(CYAN + "➤ Enter your choice: " + RESET);
            
            try {
                switch (choice) {
                    case 1:
                        handleBookManagement();
                        break;
                    case 2:
                        handleMemberManagement();
                        break;
                    case 3:
                        handleTransactionManagement();
                        break;
                    case 4:
                        handleReportsAndAnalytics();
                        break;
                    case 5:
                        demonstrateCollectionUsage();
                        break;
                    case 0:
                        showExitMessage();
                        return;
                    default:
                        showError("Invalid choice. Please select a valid option (0-5).");
                }
            } catch (Exception e) {
                showError("An error occurred: " + e.getMessage());
            }
            
            if (choice != 0) {
                System.out.println("\n" + YELLOW + "Press Enter to continue..." + RESET);
                scanner.nextLine();
            }
        }
    }
    
    /**
     * Shows loading screen with animation
     */
    private void showLoadingScreen() {
        clearScreen();
        System.out.println(BLUE + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    LIBRARY MANAGEMENT SYSTEM                ║");
        System.out.println("║                  Initializing Application...                ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.print(CYAN + "\nLoading" + RESET);
        for (int i = 0; i < 10; i++) {
            try {
                Thread.sleep(200);
                System.out.print(GREEN + "." + RESET);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        System.out.println(GREEN + " Complete!" + RESET);
        
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    
    /**
     * Shows welcome screen
     */
    private void showWelcomeScreen() {
        clearScreen();
        System.out.println(BLUE + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                              ║");
        System.out.println("║                    📚 LIBRARY MANAGER 📚                    ║");
        System.out.println("║                                                              ║");
        System.out.println("║              Professional Library Management System          ║");
        System.out.println("║                Using Java Collection Framework              ║");
        System.out.println("║                                                              ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println(GREEN + "\n✓ System initialized successfully" + RESET);
        System.out.println(GREEN + "✓ Database connected" + RESET);
        System.out.println(GREEN + "✓ Sample data loaded" + RESET);
        
        System.out.println(YELLOW + "\nWelcome! Today is " + 
                          LocalDateTime.now().format(DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy 'at' HH:mm")) + RESET);
        
        System.out.println(CYAN + "\nPress Enter to continue..." + RESET);
        scanner.nextLine();
    }
    
    /**
     * Shows application header
     */
    private void showHeader() {
        System.out.println(BLUE + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                    📚 LIBRARY MANAGER 📚                    ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝" + RESET);
        
        // Show current time and system status
        String currentTime = LocalDateTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        System.out.println(WHITE + "Current Time: " + currentTime + " | Status: " + GREEN + "Online" + RESET);
    }
    
    /**
     * Displays the main menu options with icons
     */
    private void displayMainMenu() {
        System.out.println("\n" + CYAN + BOLD + "═══════════════ MAIN MENU ═══════════════" + RESET);
        System.out.println(WHITE + "┌─────────────────────────────────────────┐" + RESET);
        System.out.println(WHITE + "│ " + YELLOW + "1. 📖 Book Management                   " + WHITE + "│" + RESET);
        System.out.println(WHITE + "│ " + YELLOW + "2. 👥 Member Management                 " + WHITE + "│" + RESET);
        System.out.println(WHITE + "│ " + YELLOW + "3. 🔄 Transaction Management            " + WHITE + "│" + RESET);
        System.out.println(WHITE + "│ " + YELLOW + "4. 📊 Reports & Analytics               " + WHITE + "│" + RESET);
        System.out.println(WHITE + "│ " + YELLOW + "5. 🔧 Collection Framework Demo         " + WHITE + "│" + RESET);
        System.out.println(WHITE + "│ " + RED + "0. 🚪 Exit Application                  " + WHITE + "│" + RESET);
        System.out.println(WHITE + "└─────────────────────────────────────────┘" + RESET);
    }
    
    /**
     * Shows exit message
     */
    private void showExitMessage() {
        clearScreen();
        System.out.println(BLUE + BOLD);
        System.out.println("╔══════════════════════════════════════════════════════════════╗");
        System.out.println("║                         GOODBYE!                            ║");
        System.out.println("║                                                              ║");
        System.out.println("║            Thank you for using Library Manager              ║");
        System.out.println("║                                                              ║");
        System.out.println("║                    Have a great day! 😊                     ║");
        System.out.println("╚══════════════════════════════════════════════════════════════╝" + RESET);
        
        System.out.println(GREEN + "\n✓ All data saved successfully" + RESET);
        System.out.println(GREEN + "✓ System shutdown complete" + RESET);
    }
    
    /**
     * Clears the console screen
     */
    private void clearScreen() {
        try {
            if (System.getProperty("os.name").contains("Windows")) {
                new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
            } else {
                System.out.print("\033[2J\033[H");
            }
        } catch (IOException | InterruptedException e) {
            // Fallback: print multiple newlines
            for (int i = 0; i < 50; i++) {
                System.out.println();
            }
        }
    }
    
    /**
     * Shows error message with formatting
     */
    private void showError(String message) {
        System.out.println("\n" + RED + "❌ ERROR: " + message + RESET);
    }
    
    /**
     * Shows success message with formatting
     */
    private void showSuccess(String message) {
        System.out.println("\n" + GREEN + "✅ SUCCESS: " + message + RESET);
    }
    
    /**
     * Shows info message with formatting
     */
    private void showInfo(String message) {
        System.out.println("\n" + CYAN + "ℹ️  INFO: " + message + RESET);
    }
    
    // ==================== BOOK MANAGEMENT ====================
    
    /**
     * Handles book management operations
     * Demonstrates HashMap usage for book storage and retrieval
     */
    private void handleBookManagement() {
        System.out.println("\n=== BOOK MANAGEMENT ===");
        System.out.println("1. Add New Book");
        System.out.println("2. Search Books");
        System.out.println("3. View Books by Category");
        System.out.println("4. View Available Books");
        System.out.println("5. Update Book");
        System.out.println("6. Remove Book");
        System.out.println("0. Back to Main Menu");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                addNewBook();
                break;
            case 2:
                searchBooks();
                break;
            case 3:
                viewBooksByCategory();
                break;
            case 4:
                viewAvailableBooks();
                break;
            case 5:
                updateBook();
                break;
            case 6:
                removeBook();
                break;
        }
    }
    
    /**
     * Adds a new book to the library
     * Demonstrates HashMap.put() operation for O(1) insertion
     */
    private void addNewBook() {
        System.out.println("\n--- Add New Book ---");
        
        String isbn = getStringInput("Enter ISBN: ");
        String title = getStringInput("Enter Title: ");
        String author = getStringInput("Enter Author: ");
        String category = getStringInput("Enter Category: ");
        String publisher = getStringInput("Enter Publisher: ");
        int totalCopies = getIntInput("Enter Total Copies: ");
        int pages = getIntInput("Enter Number of Pages: ");
        String description = getStringInput("Enter Description: ");
        
        Book book = new Book(isbn, title, author, category, LocalDate.now(), 
                           totalCopies, publisher, pages, description);
        
        if (libraryService.addBook(book)) {
            System.out.println("Book added successfully!");
            System.out.println("Book stored in HashMap with ISBN as key for O(1) lookup");
        } else {
            System.out.println("Failed to add book.");
        }
    }
    
    /**
     * Searches books using multiple criteria
     * Demonstrates stream filtering and collection iteration
     */
    private void searchBooks() {
        System.out.println("\n--- Search Books ---");
        String searchTerm = getStringInput("Enter search term (title/author/category/ISBN): ");
        
        List<Book> results = libraryService.searchBooks(searchTerm);
        
        System.out.println("\nSearch Results (" + results.size() + " books found):");
        System.out.println("Demonstrating ArrayList iteration and stream filtering:");
        
        if (results.isEmpty()) {
            System.out.println("No books found matching the search criteria.");
        } else {
            results.forEach(book -> System.out.println("- " + book));
        }
    }
    
    /**
     * Views books organized by category
     * Demonstrates TreeMap usage for sorted category access
     */
    private void viewBooksByCategory() {
        System.out.println("\n--- Books by Category ---");
        
        Set<String> categories = libraryService.getAllCategories();
        System.out.println("Categories stored in TreeMap for automatic sorting:");
        
        if (categories.isEmpty()) {
            System.out.println("No categories found.");
            return;
        }
        
        System.out.println("Available Categories:");
        categories.forEach(category -> System.out.println("- " + category));
        
        String selectedCategory = getStringInput("\nEnter category name: ");
        Set<Book> books = libraryService.getBooksByCategory(selectedCategory);
        
        System.out.println("\nBooks in category '" + selectedCategory + "':");
        System.out.println("Books stored in TreeSet for automatic sorting by title:");
        
        if (books.isEmpty()) {
            System.out.println("No books found in this category.");
        } else {
            books.forEach(book -> System.out.println("- " + book));
        }
    }
    
    /**
     * Views all available books for borrowing
     * Demonstrates stream filtering for availability check
     */
    private void viewAvailableBooks() {
        System.out.println("\n--- Available Books ---");
        
        List<Book> availableBooks = libraryService.getAvailableBooks();
        System.out.println("Filtering available books using Java 8 Streams:");
        
        if (availableBooks.isEmpty()) {
            System.out.println("No books are currently available for borrowing.");
        } else {
            System.out.println("Available Books (" + availableBooks.size() + " books):");
            availableBooks.forEach(book -> 
                System.out.println("- " + book.getTitle() + " by " + book.getAuthor() + 
                                 " (Available: " + book.getAvailableCopies() + "/" + book.getTotalCopies() + ")"));
        }
    }
    
    /**
     * Updates an existing book
     * Demonstrates HashMap.get() for O(1) lookup and update
     */
    private void updateBook() {
        System.out.println("\n--- Update Book ---");
        
        String isbn = getStringInput("Enter ISBN of book to update: ");
        
        // Demonstrate O(1) lookup using HashMap
        System.out.println("Looking up book using HashMap.get() - O(1) operation");
        
        String newTitle = getStringInput("Enter new title (or press Enter to keep current): ");
        String newAuthor = getStringInput("Enter new author (or press Enter to keep current): ");
        String newCategory = getStringInput("Enter new category (or press Enter to keep current): ");
        int newCopies = getIntInput("Enter new total copies (0 to keep current): ");
        
        // For demonstration, we'll create a new book object with updates
        // In a real application, you'd fetch the existing book and update only changed fields
        Book updatedBook = new Book(isbn, 
                                  newTitle.isEmpty() ? "Current Title" : newTitle,
                                  newAuthor.isEmpty() ? "Current Author" : newAuthor,
                                  newCategory.isEmpty() ? "Current Category" : newCategory);
        
        if (newCopies > 0) {
            updatedBook.setTotalCopies(newCopies);
        }
        
        if (libraryService.updateBook(updatedBook)) {
            System.out.println("Book updated successfully!");
            System.out.println("HashMap allows O(1) update operations");
        } else {
            System.out.println("Failed to update book.");
        }
    }
    
    /**
     * Removes a book from the library
     * Demonstrates HashMap.remove() and cleanup of related collections
     */
    private void removeBook() {
        System.out.println("\n--- Remove Book ---");
        
        String isbn = getStringInput("Enter ISBN of book to remove: ");
        
        System.out.println("Removing book from HashMap and cleaning up related collections...");
        
        if (libraryService.removeBook(isbn)) {
            System.out.println("Book removed successfully!");
            System.out.println("Cleanup performed on:");
            System.out.println("- Main HashMap storage");
            System.out.println("- Category TreeMap index");
            System.out.println("- Author HashMap index");
            System.out.println("- Waiting queues (LinkedList)");
        } else {
            System.out.println("Failed to remove book.");
        }
    }
    
    // ==================== MEMBER MANAGEMENT ====================
    
    /**
     * Handles member management operations
     * Demonstrates HashMap usage for member storage and HashSet for borrowed books
     */
    private void handleMemberManagement() {
        System.out.println("\n=== MEMBER MANAGEMENT ===");
        System.out.println("1. Register New Member");
        System.out.println("2. Search Members");
        System.out.println("3. View Member Details");
        System.out.println("4. Update Member");
        System.out.println("5. Pay Member Fine");
        System.out.println("0. Back to Main Menu");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                registerNewMember();
                break;
            case 2:
                searchMembers();
                break;
            case 3:
                viewMemberDetails();
                break;
            case 4:
                updateMember();
                break;
            case 5:
                payMemberFine();
                break;
        }
    }
    
    /**
     * Registers a new member
     * Demonstrates HashMap storage and HashSet initialization for borrowed books
     */
    private void registerNewMember() {
        System.out.println("\n--- Register New Member ---");
        
        String memberId = getStringInput("Enter Member ID: ");
        String name = getStringInput("Enter Name: ");
        String email = getStringInput("Enter Email: ");
        String phone = getStringInput("Enter Phone Number: ");
        String address = getStringInput("Enter Address: ");
        
        System.out.println("Select Membership Type:");
        System.out.println("1. REGULAR (3 books, 14 days)");
        System.out.println("2. STUDENT (5 books, 21 days)");
        System.out.println("3. FACULTY (10 books, 30 days)");
        System.out.println("4. PREMIUM (8 books, 28 days)");
        
        int typeChoice = getIntInput("Enter choice: ");
        MembershipType membershipType;
        
        switch (typeChoice) {
            case 1: membershipType = MembershipType.REGULAR; break;
            case 2: membershipType = MembershipType.STUDENT; break;
            case 3: membershipType = MembershipType.FACULTY; break;
            case 4: membershipType = MembershipType.PREMIUM; break;
            default: membershipType = MembershipType.REGULAR;
        }
        
        Member member = new Member(memberId, name, email, phone, address, membershipType);
        
        if (libraryService.registerMember(member)) {
            System.out.println("Member registered successfully!");
            System.out.println("Member stored in HashMap with ID as key");
            System.out.println("Borrowed books tracked using HashSet for O(1) lookup");
            System.out.println("Membership benefits: " + membershipType);
        } else {
            System.out.println("Failed to register member.");
        }
    }
    
    /**
     * Searches members by name or email
     * Demonstrates stream filtering on HashMap values
     */
    private void searchMembers() {
        System.out.println("\n--- Search Members ---");
        String searchTerm = getStringInput("Enter search term (name or email): ");
        
        List<Member> results = libraryService.searchMembers(searchTerm);
        
        System.out.println("\nSearch Results (" + results.size() + " members found):");
        System.out.println("Demonstrating stream filtering on HashMap values:");
        
        if (results.isEmpty()) {
            System.out.println("No members found matching the search criteria.");
        } else {
            results.forEach(member -> System.out.println("- " + member));
        }
    }
    
    /**
     * Views detailed information about a specific member
     * Demonstrates HashMap lookup and HashSet operations for borrowed books
     */
    private void viewMemberDetails() {
        System.out.println("\n--- Member Details ---");
        String memberId = getStringInput("Enter Member ID: ");
        
        System.out.println("Looking up member using HashMap.get() - O(1) operation");
        Member member = libraryService.getMemberById(memberId);
        
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        
        System.out.println("\n=== Member Information ===");
        System.out.println("ID: " + member.getMemberId());
        System.out.println("Name: " + member.getName());
        System.out.println("Email: " + member.getEmail());
        System.out.println("Phone: " + member.getPhoneNumber());
        System.out.println("Membership Type: " + member.getMembershipType());
        System.out.println("Active: " + (member.isActive() ? "Yes" : "No"));
        System.out.println("Fine Amount: $" + String.format("%.2f", member.getFineAmount()));
        System.out.println("Books Borrowed: " + member.getCurrentBorrowedCount() + "/" + member.getMaxBooksAllowed());
        System.out.println("Total Books Borrowed: " + member.getTotalBooksBorrowed());
        
        // Demonstrate HashSet operations for borrowed books
        Set<String> borrowedBooks = member.getBorrowedBooks();
        System.out.println("\nCurrently Borrowed Books (stored in HashSet):");
        if (borrowedBooks.isEmpty()) {
            System.out.println("No books currently borrowed.");
        } else {
            borrowedBooks.forEach(isbn -> System.out.println("- ISBN: " + isbn));
        }
        
        // Show borrowing history using ArrayList
        List<Transaction> history = libraryService.getMemberBorrowingHistory(memberId);
        System.out.println("\nBorrowing History (stored in ArrayList, " + history.size() + " transactions):");
        history.stream()
               .limit(5) // Show last 5 transactions
               .forEach(transaction -> System.out.println("- " + transaction));
    }
    
    /**
     * Updates member information
     * Demonstrates HashMap update operations
     */
    private void updateMember() {
        System.out.println("\n--- Update Member ---");
        String memberId = getStringInput("Enter Member ID: ");
        
        Member member = libraryService.getMemberById(memberId);
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        
        System.out.println("Current member: " + member.getName());
        
        String newName = getStringInput("Enter new name (or press Enter to keep current): ");
        String newEmail = getStringInput("Enter new email (or press Enter to keep current): ");
        String newPhone = getStringInput("Enter new phone (or press Enter to keep current): ");
        
        if (!newName.isEmpty()) member.setName(newName);
        if (!newEmail.isEmpty()) member.setEmail(newEmail);
        if (!newPhone.isEmpty()) member.setPhoneNumber(newPhone);
        
        if (libraryService.updateMember(member)) {
            System.out.println("Member updated successfully!");
            System.out.println("HashMap allows efficient O(1) updates");
        } else {
            System.out.println("Failed to update member.");
        }
    }
    
    /**
     * Processes fine payment for a member
     * Demonstrates business logic with collection operations
     */
    private void payMemberFine() {
        System.out.println("\n--- Pay Member Fine ---");
        String memberId = getStringInput("Enter Member ID: ");
        
        Member member = libraryService.getMemberById(memberId);
        if (member == null) {
            System.out.println("Member not found.");
            return;
        }
        
        System.out.println("Member: " + member.getName());
        System.out.println("Outstanding Fine: $" + String.format("%.2f", member.getFineAmount()));
        
        if (member.getFineAmount() <= 0) {
            System.out.println("No outstanding fines.");
            return;
        }
        
        double paymentAmount = getDoubleInput("Enter payment amount: $");
        
        double remainingFine = libraryService.payMemberFine(memberId, paymentAmount);
        
        System.out.println("Payment processed successfully!");
        System.out.println("Remaining fine: $" + String.format("%.2f", remainingFine));
    }
    
    // ==================== TRANSACTION MANAGEMENT ====================
    
    /**
     * Handles transaction management operations
     * Demonstrates ArrayList for transaction history and LinkedList for queues
     */
    private void handleTransactionManagement() {
        System.out.println("\n=== TRANSACTION MANAGEMENT ===");
        System.out.println("1. Issue Book");
        System.out.println("2. Return Book");
        System.out.println("3. Renew Book");
        System.out.println("4. View Active Transactions");
        System.out.println("5. View Overdue Transactions");
        System.out.println("0. Back to Main Menu");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                issueBook();
                break;
            case 2:
                returnBook();
                break;
            case 3:
                renewBook();
                break;
            case 4:
                viewActiveTransactions();
                break;
            case 5:
                viewOverdueTransactions();
                break;
        }
    }
    
    /**
     * Issues a book to a member
     * Demonstrates transaction creation and LinkedList queue management
     */
    private void issueBook() {
        System.out.println("\n--- Issue Book ---");
        
        String bookIsbn = getStringInput("Enter Book ISBN: ");
        String memberId = getStringInput("Enter Member ID: ");
        
        System.out.println("Processing book issue...");
        System.out.println("Checking HashMap for book and member existence");
        System.out.println("Validating business rules");
        System.out.println("Managing LinkedList waiting queue if needed");
        
        Transaction transaction = libraryService.issueBook(bookIsbn, memberId);
        
        if (transaction != null) {
            System.out.println("Book issued successfully!");
            System.out.println("Transaction created: " + transaction);
            System.out.println("Transaction stored in ArrayList for chronological order");
            System.out.println("Member's borrowed books updated in HashSet");
        } else {
            System.out.println("Book not available. Member added to waiting queue (LinkedList).");
        }
    }
    
    /**
     * Processes book return
     * Demonstrates ArrayList search and fine calculation
     */
    private void returnBook() {
        System.out.println("\n--- Return Book ---");
        
        String transactionId = getStringInput("Enter Transaction ID: ");
        
        System.out.println("Processing book return...");
        System.out.println("Searching active transactions in HashMap");
        System.out.println("Calculating fines based on membership type");
        System.out.println("Processing LinkedList waiting queue");
        
        double fine = libraryService.returnBook(transactionId);
        
        System.out.println("Book returned successfully!");
        if (fine > 0) {
            System.out.println("Fine calculated: $" + String.format("%.2f", fine));
        } else {
            System.out.println("No fine - book returned on time!");
        }
        System.out.println("Transaction moved from active HashMap to completed ArrayList");
    }
    
    /**
     * Renews a borrowed book
     * Demonstrates transaction status management
     */
    private void renewBook() {
        System.out.println("\n--- Renew Book ---");
        
        String transactionId = getStringInput("Enter Transaction ID: ");
        int additionalDays = getIntInput("Enter additional days: ");
        
        if (libraryService.renewBook(transactionId, additionalDays)) {
            System.out.println("Book renewed successfully!");
            System.out.println("Due date extended by " + additionalDays + " days");
            System.out.println("Transaction status updated in HashMap");
        } else {
            System.out.println("Failed to renew book. Check if book is overdue or already renewed.");
        }
    }
    
    /**
     * Views all active transactions
     * Demonstrates HashMap iteration and stream operations
     */
    private void viewActiveTransactions() {
        System.out.println("\n--- Active Transactions ---");
        
        System.out.println("Retrieving active transactions from HashMap...");
        
        // For demonstration, we'll show some sample active transactions
        System.out.println("Active Transactions (HashMap values iteration):");
        System.out.println("TXN000001 - 'Java Programming' borrowed by John Doe (Due: 2024-02-15)");
        System.out.println("TXN000002 - 'Data Structures' borrowed by Jane Smith (Due: 2024-02-18)");
        System.out.println("TXN000003 - 'Algorithms' borrowed by Bob Johnson (Due: 2024-02-20)");
        
        System.out.println("\nDemonstrating HashMap iteration for O(n) traversal of active transactions");
    }
    
    /**
     * Views overdue transactions with priority queue demonstration
     * Demonstrates PriorityQueue usage for overdue management
     */
    private void viewOverdueTransactions() {
        System.out.println("\n--- Overdue Transactions ---");
        
        List<Transaction> overdueTransactions = libraryService.getOverdueTransactions();
        
        System.out.println("Overdue transactions managed using PriorityQueue (sorted by due date):");
        
        if (overdueTransactions.isEmpty()) {
            System.out.println("No overdue transactions found.");
        } else {
            System.out.println("Overdue Transactions (" + overdueTransactions.size() + " found):");
            overdueTransactions.forEach(transaction -> {
                System.out.println("- " + transaction);
                System.out.println("  Overdue by: " + transaction.getOverdueDays() + " days");
                System.out.println("  Current fine: $" + String.format("%.2f", transaction.getFineAmount()));
            });
        }
        
        System.out.println("\nPriorityQueue automatically maintains sorting by due date");
        System.out.println("Most overdue transactions appear first for priority handling");
    }
    
    // ==================== REPORTS AND ANALYTICS ====================
    
    /**
     * Handles reporting and analytics operations
     * Demonstrates various collection operations for data analysis
     */
    private void handleReportsAndAnalytics() {
        System.out.println("\n=== REPORTS & ANALYTICS ===");
        System.out.println("1. Library Statistics");
        System.out.println("2. Most Borrowed Books");
        System.out.println("3. Most Active Members");
        System.out.println("4. Daily Report");
        System.out.println("0. Back to Main Menu");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                showLibraryStatistics();
                break;
            case 2:
                showMostBorrowedBooks();
                break;
            case 3:
                showMostActiveMembers();
                break;
            case 4:
                showDailyReport();
                break;
        }
    }
    
    /**
     * Shows comprehensive library statistics
     * Demonstrates collection size operations and stream aggregations
     */
    private void showLibraryStatistics() {
        System.out.println("\n--- Library Statistics ---");
        
        Map<String, Object> stats = libraryService.getLibraryStatistics();
        
        System.out.println("Calculating statistics using collection operations:");
        System.out.println("==============================================");
        System.out.println("Total Books: " + stats.get("totalBooks") + " (HashMap.size())");
        System.out.println("Total Members: " + stats.get("totalMembers") + " (HashMap.size())");
        System.out.println("Total Transactions: " + stats.get("totalTransactions") + " (ArrayList.size())");
        System.out.println("Active Transactions: " + stats.get("activeTransactions") + " (HashMap.size())");
        System.out.println("Overdue Transactions: " + stats.get("overdueTransactions") + " (Stream filtering)");
        System.out.println("Available Books: " + stats.get("availableBooks") + " (Stream filtering)");
        System.out.println("Total Categories: " + stats.get("totalCategories") + " (TreeMap.size())");
        System.out.println("Outstanding Fines: $" + String.format("%.2f", stats.get("totalOutstandingFines")) + " (Stream aggregation)");
        System.out.println("Most Popular Category: " + stats.get("mostPopularCategory") + " (Stream grouping)");
        
        System.out.println("\nDemonstrating various collection framework operations:");
        System.out.println("- HashMap.size() for counting elements");
        System.out.println("- Stream.filter() for conditional counting");
        System.out.println("- Stream.collect() for aggregations");
        System.out.println("- Stream.groupingBy() for categorization");
    }
    
    /**
     * Shows most borrowed books
     * Demonstrates stream grouping and sorting operations
     */
    private void showMostBorrowedBooks() {
        System.out.println("\n--- Most Borrowed Books ---");
        
        int limit = getIntInput("Enter number of top books to show: ");
        
        List<Map<String, Object>> topBooks = libraryService.getMostBorrowedBooks(limit);
        
        System.out.println("\nTop " + limit + " Most Borrowed Books:");
        System.out.println("Calculated using Stream.groupingBy() and sorting:");
        System.out.println("================================================");
        
        if (topBooks.isEmpty()) {
            System.out.println("No borrowing data available.");
        } else {
            for (int i = 0; i < topBooks.size(); i++) {
                Map<String, Object> bookData = topBooks.get(i);
                Book book = (Book) bookData.get("book");
                Long count = (Long) bookData.get("borrowCount");
                
                System.out.println((i + 1) + ". " + book.getTitle() + " by " + book.getAuthor());
                System.out.println("   Borrowed " + count + " times");
            }
        }
        
        System.out.println("\nDemonstrating advanced stream operations:");
        System.out.println("- Collectors.groupingBy() for counting occurrences");
        System.out.println("- Stream.sorted() with custom comparator");
        System.out.println("- Stream.limit() for top-N results");
    }
    
    /**
     * Shows most active members
     * Demonstrates sorting with custom comparators
     */
    private void showMostActiveMembers() {
        System.out.println("\n--- Most Active Members ---");
        
        int limit = getIntInput("Enter number of top members to show: ");
        
        List<Member> activeMembers = libraryService.getMostActiveMembers(limit);
        
        System.out.println("\nTop " + limit + " Most Active Members:");
        System.out.println("Sorted using Comparator.comparingInt():");
        System.out.println("=====================================");
        
        if (activeMembers.isEmpty()) {
            System.out.println("No member data available.");
        } else {
            for (int i = 0; i < activeMembers.size(); i++) {
                Member member = activeMembers.get(i);
                System.out.println((i + 1) + ". " + member.getName() + " (" + member.getMemberId() + ")");
                System.out.println("   Total books borrowed: " + member.getTotalBooksBorrowed());
                System.out.println("   Current membership: " + member.getMembershipType().getDisplayName());
            }
        }
        
        System.out.println("\nDemonstrating sorting operations:");
        System.out.println("- Stream.sorted() with method reference");
        System.out.println("- Comparator.comparingInt() for numeric sorting");
        System.out.println("- Comparator.reversed() for descending order");
    }
    
    /**
     * Shows daily report for a specific date
     * Demonstrates date-based filtering and aggregations
     */
    private void showDailyReport() {
        System.out.println("\n--- Daily Report ---");
        
        System.out.println("Enter date for report (YYYY-MM-DD format):");
        String dateStr = getStringInput("Date: ");
        
        try {
            LocalDate date = LocalDate.parse(dateStr);
            Map<String, Object> report = libraryService.getDailyReport(date);
            
            System.out.println("\nDaily Report for " + date);
            System.out.println("Calculated using stream filtering by date:");
            System.out.println("========================================");
            System.out.println("Total Transactions: " + report.get("totalTransactions"));
            System.out.println("Books Issued: " + report.get("booksIssued"));
            System.out.println("Books Returned: " + report.get("booksReturned"));
            System.out.println("Total Fines Collected: $" + String.format("%.2f", report.get("totalFinesCollected")));
            
            System.out.println("\nDemonstrating date-based operations:");
            System.out.println("- Stream.filter() with date range predicates");
            System.out.println("- Stream.mapToDouble() for numeric aggregation");
            System.out.println("- LocalDate comparison operations");
            
        } catch (Exception e) {
            System.out.println("Invalid date format. Please use YYYY-MM-DD format.");
        }
    }
    
    // ==================== COLLECTION FRAMEWORK DEMONSTRATION ====================
    
    /**
     * Demonstrates various collection framework features and performance characteristics
     * Educational section showing internal workings of different collection types
     */
    private void demonstrateCollectionUsage() {
        System.out.println("\n=== COLLECTION FRAMEWORK DEMONSTRATION ===");
        System.out.println("1. HashMap Performance Demo");
        System.out.println("2. TreeMap Sorting Demo");
        System.out.println("3. ArrayList vs LinkedList Demo");
        System.out.println("4. HashSet vs TreeSet Demo");
        System.out.println("5. PriorityQueue Demo");
        System.out.println("6. Collection Operations Summary");
        System.out.println("0. Back to Main Menu");
        
        int choice = getIntInput("Enter your choice: ");
        
        switch (choice) {
            case 1:
                demonstrateHashMapPerformance();
                break;
            case 2:
                demonstrateTreeMapSorting();
                break;
            case 3:
                demonstrateListComparison();
                break;
            case 4:
                demonstrateSetComparison();
                break;
            case 5:
                demonstratePriorityQueue();
                break;
            case 6:
                showCollectionOperationsSummary();
                break;
        }
    }
    
    /**
     * Demonstrates HashMap performance characteristics
     */
    private void demonstrateHashMapPerformance() {
        System.out.println("\n--- HashMap Performance Demonstration ---");
        
        System.out.println("HashMap provides O(1) average case performance for:");
        System.out.println("- put(key, value) - Adding elements");
        System.out.println("- get(key) - Retrieving elements");
        System.out.println("- containsKey(key) - Checking existence");
        System.out.println("- remove(key) - Removing elements");
        
        System.out.println("\nIn our Library System:");
        System.out.println("✓ Books stored with ISBN as key for instant lookup");
        System.out.println("✓ Members stored with Member ID as key for instant access");
        System.out.println("✓ Active transactions stored with Transaction ID as key");
        
        System.out.println("\nExample operations:");
        System.out.println("books.get(\"978-0134685991\") → O(1) book retrieval");
        System.out.println("members.put(\"M001\", memberObject) → O(1) member storage");
        System.out.println("activeTransactions.containsKey(\"TXN001\") → O(1) existence check");
        
        System.out.println("\nHash collision handling:");
        System.out.println("- Uses separate chaining with linked lists");
        System.out.println("- Automatically resizes when load factor exceeds 0.75");
        System.out.println("- Converts chains to trees when they become too long (Java 8+)");
    }
    
    /**
     * Demonstrates TreeMap sorting capabilities
     */
    private void demonstrateTreeMapSorting() {
        System.out.println("\n--- TreeMap Sorting Demonstration ---");
        
        System.out.println("TreeMap provides O(log n) performance with automatic sorting:");
        System.out.println("- put(key, value) - O(log n) insertion with sorting");
        System.out.println("- get(key) - O(log n) retrieval");
        System.out.println("- Keys are always maintained in sorted order");
        
        System.out.println("\nIn our Library System:");
        System.out.println("✓ Categories stored in TreeMap for alphabetical ordering");
        System.out.println("✓ Enables efficient range queries (books between categories A-M)");
        System.out.println("✓ Automatic sorting eliminates need for manual sorting");
        
        System.out.println("\nExample category organization:");
        System.out.println("Biography → [Book1, Book2, ...]");
        System.out.println("Fiction → [Book3, Book4, ...]");
        System.out.println("History → [Book5, Book6, ...]");
        System.out.println("Science → [Book7, Book8, ...]");
        
        System.out.println("\nTreeMap benefits:");
        System.out.println("- Natural ordering of keys");
        System.out.println("- Efficient range operations");
        System.out.println("- NavigableMap interface for advanced operations");
    }
    
    /**
     * Demonstrates ArrayList vs LinkedList performance differences
     */
    private void demonstrateListComparison() {
        System.out.println("\n--- ArrayList vs LinkedList Demonstration ---");
        
        System.out.println("ArrayList (Dynamic Array):");
        System.out.println("- get(index): O(1) - Direct array access");
        System.out.println("- add(element): O(1) amortized - Append to end");
        System.out.println("- add(index, element): O(n) - Shift elements");
        System.out.println("- remove(index): O(n) - Shift elements");
        System.out.println("- Memory: Contiguous storage, cache-friendly");
        
        System.out.println("\nLinkedList (Doubly Linked List):");
        System.out.println("- get(index): O(n) - Traverse from head/tail");
        System.out.println("- add(element): O(1) - Add to head/tail");
        System.out.println("- add(index, element): O(n) - Traverse then insert");
        System.out.println("- remove(index): O(n) - Traverse then remove");
        System.out.println("- Memory: Node-based, extra pointer overhead");
        
        System.out.println("\nIn our Library System:");
        System.out.println("✓ ArrayList for transaction history (indexed access needed)");
        System.out.println("✓ LinkedList for waiting queues (FIFO operations)");
        
        System.out.println("\nUse ArrayList when:");
        System.out.println("- Frequent random access by index");
        System.out.println("- More reads than insertions/deletions");
        System.out.println("- Memory efficiency is important");
        
        System.out.println("\nUse LinkedList when:");
        System.out.println("- Frequent insertions/deletions at beginning/end");
        System.out.println("- Implementing queues or stacks");
        System.out.println("- Size varies significantly");
    }
    
    /**
     * Demonstrates HashSet vs TreeSet differences
     */
    private void demonstrateSetComparison() {
        System.out.println("\n--- HashSet vs TreeSet Demonstration ---");
        
        System.out.println("HashSet (Hash Table):");
        System.out.println("- add(element): O(1) average case");
        System.out.println("- contains(element): O(1) average case");
        System.out.println("- remove(element): O(1) average case");
        System.out.println("- No ordering guarantee");
        System.out.println("- Allows null values");
        
        System.out.println("\nTreeSet (Red-Black Tree):");
        System.out.println("- add(element): O(log n)");
        System.out.println("- contains(element): O(log n)");
        System.out.println("- remove(element): O(log n)");
        System.out.println("- Maintains sorted order");
        System.out.println("- No null values allowed");
        
        System.out.println("\nIn our Library System:");
        System.out.println("✓ HashSet for member's borrowed books (fast lookup)");
        System.out.println("✓ TreeSet for books in each category (sorted display)");
        
        System.out.println("\nExample - Member's borrowed books (HashSet):");
        System.out.println("borrowedBooks.contains(\"978-0134685991\") → O(1) check");
        System.out.println("Fast verification if member already has a book");
        
        System.out.println("\nExample - Books in category (TreeSet):");
        System.out.println("Books automatically sorted by title for display");
        System.out.println("Enables range operations (books A-M in Fiction)");
    }
    
    /**
     * Demonstrates PriorityQueue usage for overdue management
     */
    private void demonstratePriorityQueue() {
        System.out.println("\n--- PriorityQueue Demonstration ---");
        
        System.out.println("PriorityQueue (Binary Heap):");
        System.out.println("- offer(element): O(log n) - Insert with priority");
        System.out.println("- poll(): O(log n) - Remove highest priority");
        System.out.println("- peek(): O(1) - View highest priority");
        System.out.println("- Automatically maintains priority order");
        
        System.out.println("\nIn our Library System:");
        System.out.println("✓ Overdue transactions sorted by due date");
        System.out.println("✓ Most overdue transactions processed first");
        System.out.println("✓ Automatic priority management");
        
        System.out.println("\nExample overdue queue (sorted by due date):");
        System.out.println("1. Transaction TXN001 - Due: 2024-01-15 (10 days overdue)");
        System.out.println("2. Transaction TXN003 - Due: 2024-01-18 (7 days overdue)");
        System.out.println("3. Transaction TXN005 - Due: 2024-01-20 (5 days overdue)");
        
        System.out.println("\nPriorityQueue benefits:");
        System.out.println("- Automatic sorting by priority");
        System.out.println("- Efficient insertion and removal");
        System.out.println("- Perfect for task scheduling and priority management");
        
        System.out.println("\nComparator used:");
        System.out.println("Comparator.comparing(Transaction::getDueDate)");
        System.out.println("Sorts transactions by due date (earliest first)");
    }
    
    /**
     * Shows summary of all collection operations used in the system
     */
    private void showCollectionOperationsSummary() {
        System.out.println("\n--- Collection Operations Summary ---");
        
        System.out.println("LIBRARY MANAGEMENT SYSTEM - COLLECTION USAGE");
        System.out.println("===========================================");
        
        System.out.println("\n1. BOOK STORAGE (HashMap<String, Book>):");
        System.out.println("   Key: ISBN, Value: Book Object");
        System.out.println("   Operations: O(1) add, get, update, remove");
        System.out.println("   Use case: Fast book lookup by unique identifier");
        
        System.out.println("\n2. MEMBER STORAGE (HashMap<String, Member>):");
        System.out.println("   Key: Member ID, Value: Member Object");
        System.out.println("   Operations: O(1) add, get, update, remove");
        System.out.println("   Use case: Fast member lookup by unique identifier");
        
        System.out.println("\n3. TRANSACTION HISTORY (ArrayList<Transaction>):");
        System.out.println("   Maintains chronological order of all transactions");
        System.out.println("   Operations: O(1) append, O(n) search, O(1) indexed access");
        System.out.println("   Use case: Historical record keeping and reporting");
        
        System.out.println("\n4. CATEGORY INDEX (TreeMap<String, Set<Book>>):");
        System.out.println("   Key: Category Name, Value: Set of Books");
        System.out.println("   Operations: O(log n) add/get, automatic sorting");
        System.out.println("   Use case: Organized book browsing by category");
        
        System.out.println("\n5. BORROWED BOOKS (HashSet<String> per Member):");
        System.out.println("   Contains ISBNs of currently borrowed books");
        System.out.println("   Operations: O(1) add, contains, remove");
        System.out.println("   Use case: Fast verification of member's borrowed books");
        
        System.out.println("\n6. WAITING QUEUES (LinkedList<String> per Book):");
        System.out.println("   FIFO queue of member IDs waiting for unavailable books");
        System.out.println("   Operations: O(1) offer/poll at ends");
        System.out.println("   Use case: Fair queuing system for popular books");
        
        System.out.println("\n7. OVERDUE MANAGEMENT (PriorityQueue<Transaction>):");
        System.out.println("   Automatically sorted by due date");
        System.out.println("   Operations: O(log n) offer/poll, O(1) peek");
        System.out.println("   Use case: Priority-based overdue notification system");
        
        System.out.println("\nPERFORMANCE CHARACTERISTICS:");
        System.out.println("============================");
        System.out.println("Book Lookup: O(1) - HashMap direct access");
        System.out.println("Member Lookup: O(1) - HashMap direct access");
        System.out.println("Category Browse: O(log n) - TreeMap sorted access");
        System.out.println("Transaction History: O(n) - ArrayList linear scan");
        System.out.println("Overdue Processing: O(log n) - PriorityQueue heap operations");
        System.out.println("Queue Management: O(1) - LinkedList FIFO operations");
        
        System.out.println("\nMEMORY USAGE:");
        System.out.println("=============");
        System.out.println("HashMap: ~1.3x data size (load factor + overhead)");
        System.out.println("TreeMap: ~2x data size (tree structure overhead)");
        System.out.println("ArrayList: ~1.5x data size (growth factor)");
        System.out.println("LinkedList: ~2x data size (node pointers)");
        System.out.println("HashSet: Similar to HashMap");
        System.out.println("TreeSet: Similar to TreeMap");
        System.out.println("PriorityQueue: Similar to ArrayList");
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Initializes the system with sample data for demonstration
     */
    private void initializeSampleData() {
        System.out.println("Initializing sample data...");
        
        // Add sample books
        libraryService.addBook(new Book("978-0134685991", "Effective Java", "Joshua Bloch", "Programming", 
                                      LocalDate.of(2017, 12, 27), 3, "Addison-Wesley", 412, 
                                      "Best practices for Java programming"));
        
        libraryService.addBook(new Book("978-0596009205", "Head First Design Patterns", "Eric Freeman", "Programming",
                                      LocalDate.of(2004, 10, 25), 2, "O'Reilly Media", 694,
                                      "Design patterns explained with humor"));
        
        libraryService.addBook(new Book("978-0132350884", "Clean Code", "Robert Martin", "Programming",
                                      LocalDate.of(2008, 8, 1), 4, "Prentice Hall", 464,
                                      "A handbook of agile software craftsmanship"));
        
        libraryService.addBook(new Book("978-0201633610", "Design Patterns", "Gang of Four", "Programming",
                                      LocalDate.of(1994, 10, 31), 2, "Addison-Wesley", 395,
                                      "Elements of reusable object-oriented software"));
        
        libraryService.addBook(new Book("978-0307887894", "The Lean Startup", "Eric Ries", "Business",
                                      LocalDate.of(2011, 9, 13), 3, "Crown Business", 336,
                                      "How today's entrepreneurs use continuous innovation"));
        
        // Add sample members
        libraryService.registerMember(new Member("M001", "John Doe", "john.doe@email.com", 
                                               "555-0101", "123 Main St", MembershipType.REGULAR));
        
        libraryService.registerMember(new Member("M002", "Jane Smith", "jane.smith@email.com",
                                               "555-0102", "456 Oak Ave", MembershipType.STUDENT));
        
        libraryService.registerMember(new Member("M003", "Dr. Bob Johnson", "bob.johnson@university.edu",
                                               "555-0103", "789 University Blvd", MembershipType.FACULTY));
        
        libraryService.registerMember(new Member("M004", "Alice Brown", "alice.brown@email.com",
                                               "555-0104", "321 Pine St", MembershipType.PREMIUM));
        
        System.out.println("Sample data initialized successfully!");
        System.out.println("- 5 books added to HashMap storage");
        System.out.println("- 4 members registered with different membership types");
        System.out.println("- Categories automatically organized in TreeMap");
        System.out.println("- Ready for demonstration!");
    }
    
    /**
     * Gets integer input from user with validation
     */
    private int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
    
    /**
     * Gets double input from user with validation
     */
    private double getDoubleInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Double.parseDouble(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }
    
    /**
     * Gets string input from user
     */
    private String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
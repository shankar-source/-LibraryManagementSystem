package main.service;

import main.model.*;
import main.repository.LibraryRepository;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Service class providing business logic for library operations
 * 
 * This class acts as the business layer between the presentation layer
 * and the data access layer. It implements all business rules and
 * validation logic for library management operations.
 */
public class LibraryService {
    
    // Repository for data access operations
    private final LibraryRepository repository;
    
    // Base fine amount per day for overdue books
    private static final double BASE_FINE_PER_DAY = 1.0;
    
    /**
     * Constructor initializing the service with repository
     * 
     * @param repository Data access repository
     */
    public LibraryService(LibraryRepository repository) {
        this.repository = repository;
    }
    
    // ==================== BOOK MANAGEMENT ====================
    
    /**
     * Adds a new book to the library with validation
     * 
     * @param book Book to add
     * @return true if book was added successfully
     * @throws IllegalArgumentException if book data is invalid
     */
    public boolean addBook(Book book) {
        validateBook(book);
        
        // Check if book with same ISBN already exists
        if (repository.getBookByIsbn(book.getIsbn()) != null) {
            throw new IllegalArgumentException("Book with ISBN " + book.getIsbn() + " already exists");
        }
        
        return repository.addBook(book);
    }
    
    /**
     * Updates an existing book with validation
     * 
     * @param book Updated book information
     * @return true if book was updated successfully
     */
    public boolean updateBook(Book book) {
        validateBook(book);
        
        Book existingBook = repository.getBookByIsbn(book.getIsbn());
        if (existingBook == null) {
            throw new IllegalArgumentException("Book with ISBN " + book.getIsbn() + " not found");
        }
        
        return repository.updateBook(book);
    }
    
    /**
     * Removes a book from the library
     * Only allows removal if no copies are currently borrowed
     * 
     * @param isbn ISBN of book to remove
     * @return true if book was removed successfully
     */
    public boolean removeBook(String isbn) {
        if (isbn == null || isbn.trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN cannot be null or empty");
        }
        
        Book book = repository.getBookByIsbn(isbn);
        if (book == null) {
            throw new IllegalArgumentException("Book with ISBN " + isbn + " not found");
        }
        
        // Check if any copies are currently borrowed
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            throw new IllegalStateException("Cannot remove book with borrowed copies");
        }
        
        return repository.removeBook(isbn);
    }
    
    /**
     * Searches for books using multiple criteria
     * 
     * @param searchTerm Search term for title, author, category, or ISBN
     * @return List of matching books
     */
    public List<Book> searchBooks(String searchTerm) {
        return repository.searchBooks(searchTerm);
    }
    
    /**
     * Gets books by category
     * 
     * @param category Category to filter by
     * @return Set of books in the category
     */
    public Set<Book> getBooksByCategory(String category) {
        if (category == null || category.trim().isEmpty()) {
            throw new IllegalArgumentException("Category cannot be null or empty");
        }
        return repository.getBooksByCategory(category);
    }
    
    /**
     * Gets all available books for borrowing
     * 
     * @return List of available books
     */
    public List<Book> getAvailableBooks() {
        return repository.getAvailableBooks();
    }
    
    /**
     * Gets all categories in the library
     * 
     * @return Sorted set of category names
     */
    public Set<String> getAllCategories() {
        return repository.getAllCategories();
    }
    
    /**
     * Validates book data before adding or updating
     * 
     * @param book Book to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        
        if (book.getIsbn() == null || book.getIsbn().trim().isEmpty()) {
            throw new IllegalArgumentException("ISBN is required");
        }
        
        if (book.getTitle() == null || book.getTitle().trim().isEmpty()) {
            throw new IllegalArgumentException("Title is required");
        }
        
        if (book.getAuthor() == null || book.getAuthor().trim().isEmpty()) {
            throw new IllegalArgumentException("Author is required");
        }
        
        if (book.getCategory() == null || book.getCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Category is required");
        }
        
        if (book.getTotalCopies() <= 0) {
            throw new IllegalArgumentException("Total copies must be greater than 0");
        }
    }
    
    // ==================== MEMBER MANAGEMENT ====================
    
    /**
     * Registers a new member with validation
     * 
     * @param member Member to register
     * @return true if member was registered successfully
     */
    public boolean registerMember(Member member) {
        validateMember(member);
        
        // Check if member with same ID already exists
        if (repository.getMemberById(member.getMemberId()) != null) {
            throw new IllegalArgumentException("Member with ID " + member.getMemberId() + " already exists");
        }
        
        return repository.addMember(member);
    }
    
    /**
     * Updates an existing member with validation
     * 
     * @param member Updated member information
     * @return true if member was updated successfully
     */
    public boolean updateMember(Member member) {
        validateMember(member);
        
        Member existingMember = repository.getMemberById(member.getMemberId());
        if (existingMember == null) {
            throw new IllegalArgumentException("Member with ID " + member.getMemberId() + " not found");
        }
        
        return repository.updateMember(member);
    }
    
    /**
     * Removes a member from the library
     * Only allows removal if member has no active borrowings or fines
     * 
     * @param memberId ID of member to remove
     * @return true if member was removed successfully
     */
    public boolean removeMember(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID cannot be null or empty");
        }
        
        Member member = repository.getMemberById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member with ID " + memberId + " not found");
        }
        
        // Check for active borrowings
        if (member.getCurrentBorrowedCount() > 0) {
            throw new IllegalStateException("Cannot remove member with active borrowings");
        }
        
        // Check for outstanding fines
        if (member.hasFines()) {
            throw new IllegalStateException("Cannot remove member with outstanding fines");
        }
        
        return repository.removeMember(memberId);
    }
    
    /**
     * Searches for members by name or email
     * 
     * @param searchTerm Search term for name or email
     * @return List of matching members
     */
    public List<Member> searchMembers(String searchTerm) {
        return repository.searchMembers(searchTerm);
    }
    
    /**
     * Gets member by ID
     * 
     * @param memberId Member ID to search for
     * @return Member object or null if not found
     */
    public Member getMemberById(String memberId) {
        return repository.getMemberById(memberId);
    }
    
    /**
     * Processes fine payment for a member
     * 
     * @param memberId ID of member paying fine
     * @param amount Amount to pay
     * @return Remaining fine amount after payment
     */
    public double payMemberFine(String memberId, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Payment amount must be greater than 0");
        }
        
        Member member = repository.getMemberById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member with ID " + memberId + " not found");
        }
        
        double remainingFine = member.payFine(amount);
        repository.updateMember(member);
        
        return remainingFine;
    }
    
    /**
     * Validates member data before adding or updating
     * 
     * @param member Member to validate
     * @throws IllegalArgumentException if validation fails
     */
    private void validateMember(Member member) {
        if (member == null) {
            throw new IllegalArgumentException("Member cannot be null");
        }
        
        if (member.getMemberId() == null || member.getMemberId().trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID is required");
        }
        
        if (member.getName() == null || member.getName().trim().isEmpty()) {
            throw new IllegalArgumentException("Name is required");
        }
        
        if (member.getEmail() == null || member.getEmail().trim().isEmpty()) {
            throw new IllegalArgumentException("Email is required");
        }
        
        // Basic email validation
        if (!member.getEmail().contains("@") || !member.getEmail().contains(".")) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        if (member.getMembershipType() == null) {
            throw new IllegalArgumentException("Membership type is required");
        }
    }
    
    // ==================== TRANSACTION MANAGEMENT ====================
    
    /**
     * Issues a book to a member
     * Handles all business rules for book borrowing
     * 
     * @param bookIsbn ISBN of book to issue
     * @param memberId ID of member borrowing the book
     * @return Transaction object if successful, null if book added to waiting queue
     * @throws IllegalArgumentException if parameters are invalid
     * @throws IllegalStateException if borrowing rules are violated
     */
    public Transaction issueBook(String bookIsbn, String memberId) {
        if (bookIsbn == null || bookIsbn.trim().isEmpty()) {
            throw new IllegalArgumentException("Book ISBN cannot be null or empty");
        }
        
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID cannot be null or empty");
        }
        
        Book book = repository.getBookByIsbn(bookIsbn);
        if (book == null) {
            throw new IllegalArgumentException("Book with ISBN " + bookIsbn + " not found");
        }
        
        Member member = repository.getMemberById(memberId);
        if (member == null) {
            throw new IllegalArgumentException("Member with ID " + memberId + " not found");
        }
        
        // Check if member is active
        if (!member.isActive()) {
            throw new IllegalStateException("Member account is inactive");
        }
        
        // Check if member has outstanding fines (business rule: no borrowing with fines > $10)
        if (member.getFineAmount() > 10.0) {
            throw new IllegalStateException("Member has outstanding fines exceeding $10.00");
        }
        
        // Check if member can borrow more books
        if (!member.canBorrowMoreBooks()) {
            throw new IllegalStateException("Member has reached maximum borrowing limit");
        }
        
        // Check if member already has this book
        if (member.hasBorrowedBook(bookIsbn)) {
            throw new IllegalStateException("Member already has this book borrowed");
        }
        
        return repository.createTransaction(bookIsbn, memberId);
    }
    
    /**
     * Processes the return of a borrowed book
     * 
     * @param transactionId ID of transaction to complete
     * @return Fine amount calculated for the return
     * @throws IllegalArgumentException if transaction not found
     */
    public double returnBook(String transactionId) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        double fine = repository.returnBook(transactionId);
        if (fine < 0) {
            throw new IllegalArgumentException("Transaction with ID " + transactionId + " not found");
        }
        
        return fine;
    }
    
    /**
     * Renews a borrowed book for extended period
     * 
     * @param transactionId ID of transaction to renew
     * @param additionalDays Number of additional days to extend
     * @return true if renewal was successful
     */
    public boolean renewBook(String transactionId, int additionalDays) {
        if (transactionId == null || transactionId.trim().isEmpty()) {
            throw new IllegalArgumentException("Transaction ID cannot be null or empty");
        }
        
        if (additionalDays <= 0) {
            throw new IllegalArgumentException("Additional days must be greater than 0");
        }
        
        // Get active transaction
        Collection<Transaction> activeTransactions = repository.getActiveTransactions();
        Transaction transaction = activeTransactions.stream()
                .filter(t -> transactionId.equals(t.getTransactionId()))
                .findFirst()
                .orElse(null);
        
        if (transaction == null) {
            throw new IllegalArgumentException("Active transaction with ID " + transactionId + " not found");
        }
        
        // Business rule: Can only renew once and only if not overdue
        if (transaction.getStatus() == TransactionStatus.RENEWED) {
            throw new IllegalStateException("Book has already been renewed once");
        }
        
        if (transaction.isOverdue()) {
            throw new IllegalStateException("Cannot renew overdue book");
        }
        
        return transaction.renewTransaction(additionalDays);
    }
    
    /**
     * Gets borrowing history for a specific member
     * 
     * @param memberId Member ID to get history for
     * @return List of transactions for the member
     */
    public List<Transaction> getMemberBorrowingHistory(String memberId) {
        if (memberId == null || memberId.trim().isEmpty()) {
            throw new IllegalArgumentException("Member ID cannot be null or empty");
        }
        
        return repository.getMemberTransactions(memberId);
    }
    
    /**
     * Gets all currently overdue transactions
     * 
     * @return List of overdue transactions with calculated current fines
     */
    public List<Transaction> getOverdueTransactions() {
        List<Transaction> overdueTransactions = repository.getOverdueTransactions();
        
        // Update current fine amounts for display
        for (Transaction transaction : overdueTransactions) {
            Member member = repository.getMemberById(transaction.getMemberId());
            if (member != null) {
                double currentFine = transaction.calculateCurrentFine(
                    BASE_FINE_PER_DAY, 
                    member.getMembershipType().getFineRateMultiplier()
                );
                transaction.setFineAmount(currentFine);
            }
        }
        
        return overdueTransactions;
    }
    
    // ==================== REPORTING AND ANALYTICS ====================
    
    /**
     * Generates comprehensive library statistics
     * 
     * @return Map containing various library statistics
     */
    public Map<String, Object> getLibraryStatistics() {
        Map<String, Object> stats = repository.getLibraryStatistics();
        
        // Add calculated statistics
        Collection<Member> allMembers = repository.getAllMembers();
        double totalFines = allMembers.stream()
                .mapToDouble(Member::getFineAmount)
                .sum();
        stats.put("totalOutstandingFines", totalFines);
        
        // Calculate most popular category
        Map<String, Long> categoryPopularity = repository.getAllBooks().stream()
                .collect(Collectors.groupingBy(Book::getCategory, Collectors.counting()));
        
        String mostPopularCategory = categoryPopularity.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("None");
        stats.put("mostPopularCategory", mostPopularCategory);
        
        return stats;
    }
    
    /**
     * Gets most borrowed books based on transaction history
     * 
     * @param limit Number of top books to return
     * @return List of most borrowed books with borrow count
     */
    public List<Map<String, Object>> getMostBorrowedBooks(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than 0");
        }
        
        // Count borrowings per book
        Map<String, Long> borrowCounts = repository.getActiveTransactions().stream()
                .collect(Collectors.groupingBy(Transaction::getBookIsbn, Collectors.counting()));
        
        // Add completed transactions
        List<Transaction> allTransactions = new ArrayList<>();
        repository.getAllMembers().forEach(member -> 
            allTransactions.addAll(repository.getMemberTransactions(member.getMemberId())));
        
        allTransactions.stream()
                .collect(Collectors.groupingBy(Transaction::getBookIsbn, Collectors.counting()))
                .forEach((isbn, count) -> borrowCounts.merge(isbn, count, Long::sum));
        
        // Sort and limit results
        return borrowCounts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> result = new HashMap<>();
                    Book book = repository.getBookByIsbn(entry.getKey());
                    result.put("book", book);
                    result.put("borrowCount", entry.getValue());
                    return result;
                })
                .collect(Collectors.toList());
    }
    
    /**
     * Gets members with most borrowings
     * 
     * @param limit Number of top members to return
     * @return List of most active members
     */
    public List<Member> getMostActiveMembers(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("Limit must be greater than 0");
        }
        
        return repository.getAllMembers().stream()
                .sorted(Comparator.comparingInt(Member::getTotalBooksBorrowed).reversed())
                .limit(limit)
                .collect(Collectors.toList());
    }
    
    /**
     * Generates daily transaction report for a specific date
     * 
     * @param date Date to generate report for
     * @return Map containing daily statistics
     */
    public Map<String, Object> getDailyReport(LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null");
        }
        
        List<Transaction> dailyTransactions = repository.getTransactionHistory(date, date);
        
        Map<String, Object> report = new HashMap<>();
        report.put("date", date);
        report.put("totalTransactions", dailyTransactions.size());
        report.put("booksIssued", dailyTransactions.stream()
                .filter(t -> t.getStatus() == TransactionStatus.ISSUED)
                .count());
        report.put("booksReturned", dailyTransactions.stream()
                .filter(t -> t.getStatus() == TransactionStatus.RETURNED_ON_TIME || 
                           t.getStatus() == TransactionStatus.RETURNED_LATE)
                .count());
        report.put("totalFinesCollected", dailyTransactions.stream()
                .mapToDouble(Transaction::getFineAmount)
                .sum());
        
        return report;
    }
}
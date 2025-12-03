package main.repository;

import main.model.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import java.time.LocalDate;

/**
 * Repository class managing all library data using Java Collection Framework
 * 
 * This class serves as the data access layer using various collection types
 * optimized for different operations:
 * - HashMap for O(1) lookups by unique identifiers
 * - TreeMap for sorted access and range queries
 * - ArrayList for maintaining chronological order
 * - PriorityQueue for automatic sorting by priority
 * - LinkedList for efficient queue operations
 */
public class LibraryRepository {
    
    // Primary storage for books using ISBN as key for O(1) lookup
    private final Map<String, Book> books;
    
    // Primary storage for members using member ID as key for O(1) lookup
    private final Map<String, Member> members;
    
    // Transaction history maintained in chronological order
    private final List<Transaction> transactions;
    
    // Category-wise book organization using TreeMap for sorted categories
    // Each category maps to a TreeSet of books for sorted book lists
    private final Map<String, Set<Book>> booksByCategory;
    
    // Author-wise book index for quick author-based searches
    private final Map<String, Set<Book>> booksByAuthor;
    
    // Active transactions (books currently borrowed) for quick lookup
    private final Map<String, Transaction> activeTransactions;
    
    // Waiting queue for each book when all copies are borrowed
    // Using LinkedList for FIFO queue operations
    private final Map<String, Queue<String>> waitingQueues;
    
    // Priority queue for overdue notifications sorted by due date
    private final PriorityQueue<Transaction> overdueQueue;
    
    // Counter for generating unique transaction IDs
    private long transactionCounter;
    
    /**
     * Constructor initializing all collection structures
     * Uses thread-safe collections where concurrent access might occur
     */
    public LibraryRepository() {
        // Using ConcurrentHashMap for thread-safe operations
        this.books = new ConcurrentHashMap<>();
        this.members = new ConcurrentHashMap<>();
        
        // ArrayList for maintaining insertion order of transactions
        this.transactions = Collections.synchronizedList(new ArrayList<>());
        
        // TreeMap for sorted category access
        this.booksByCategory = new ConcurrentHashMap<>();
        this.booksByAuthor = new ConcurrentHashMap<>();
        this.activeTransactions = new ConcurrentHashMap<>();
        this.waitingQueues = new ConcurrentHashMap<>();
        
        // PriorityQueue sorted by due date for overdue management
        this.overdueQueue = new PriorityQueue<>(Comparator.comparing(Transaction::getDueDate));
        
        this.transactionCounter = 1;
    }
    
    // ==================== BOOK OPERATIONS ====================
    
    /**
     * Adds a new book to the library collection
     * Updates all relevant indexes for efficient searching
     * 
     * @param book Book to add
     * @return true if book was added successfully
     */
    public boolean addBook(Book book) {
        if (book == null || book.getIsbn() == null) {
            return false;
        }
        
        // Add to primary storage
        books.put(book.getIsbn(), book);
        
        // Update category index
        booksByCategory.computeIfAbsent(book.getCategory(), k -> new TreeSet<>()).add(book);
        
        // Update author index
        booksByAuthor.computeIfAbsent(book.getAuthor(), k -> new TreeSet<>()).add(book);
        
        return true;
    }
    
    /**
     * Retrieves a book by its ISBN
     * 
     * @param isbn Book ISBN to search for
     * @return Book object or null if not found
     */
    public Book getBookByIsbn(String isbn) {
        return books.get(isbn);
    }
    
    /**
     * Gets all books in the library
     * Returns a defensive copy to prevent external modification
     * 
     * @return Collection of all books
     */
    public Collection<Book> getAllBooks() {
        return new ArrayList<>(books.values());
    }
    
    /**
     * Searches books by multiple criteria using streams for filtering
     * 
     * @param searchTerm Term to search in title, author, category, or ISBN
     * @return List of matching books sorted by title
     */
    public List<Book> searchBooks(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return new ArrayList<>(books.values());
        }
        
        return books.values().stream()
                .filter(book -> book.matchesSearch(searchTerm))
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Gets books by specific category using the category index
     * 
     * @param category Category to filter by
     * @return Set of books in the category (sorted)
     */
    public Set<Book> getBooksByCategory(String category) {
        return booksByCategory.getOrDefault(category, new TreeSet<>());
    }
    
    /**
     * Gets books by specific author using the author index
     * 
     * @param author Author to filter by
     * @return Set of books by the author (sorted)
     */
    public Set<Book> getBooksByAuthor(String author) {
        return booksByAuthor.getOrDefault(author, new TreeSet<>());
    }
    
    /**
     * Gets all unique categories in the library
     * 
     * @return Sorted set of category names
     */
    public Set<String> getAllCategories() {
        return new TreeSet<>(booksByCategory.keySet());
    }
    
    /**
     * Gets available books (books with at least one copy available)
     * 
     * @return List of available books
     */
    public List<Book> getAvailableBooks() {
        return books.values().stream()
                .filter(Book::isAvailable)
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing book
     * Rebuilds indexes if category or author changed
     * 
     * @param book Updated book object
     * @return true if update was successful
     */
    public boolean updateBook(Book book) {
        if (book == null || book.getIsbn() == null || !books.containsKey(book.getIsbn())) {
            return false;
        }
        
        Book oldBook = books.get(book.getIsbn());
        
        // Remove from old indexes if category or author changed
        if (!Objects.equals(oldBook.getCategory(), book.getCategory())) {
            Set<Book> oldCategoryBooks = booksByCategory.get(oldBook.getCategory());
            if (oldCategoryBooks != null) {
                oldCategoryBooks.remove(oldBook);
            }
            booksByCategory.computeIfAbsent(book.getCategory(), k -> new TreeSet<>()).add(book);
        }
        
        if (!Objects.equals(oldBook.getAuthor(), book.getAuthor())) {
            Set<Book> oldAuthorBooks = booksByAuthor.get(oldBook.getAuthor());
            if (oldAuthorBooks != null) {
                oldAuthorBooks.remove(oldBook);
            }
            booksByAuthor.computeIfAbsent(book.getAuthor(), k -> new TreeSet<>()).add(book);
        }
        
        // Update primary storage
        books.put(book.getIsbn(), book);
        return true;
    }
    
    /**
     * Removes a book from the library
     * Cleans up all related indexes and queues
     * 
     * @param isbn ISBN of book to remove
     * @return true if book was removed successfully
     */
    public boolean removeBook(String isbn) {
        Book book = books.remove(isbn);
        if (book == null) {
            return false;
        }
        
        // Remove from category index
        Set<Book> categoryBooks = booksByCategory.get(book.getCategory());
        if (categoryBooks != null) {
            categoryBooks.remove(book);
            if (categoryBooks.isEmpty()) {
                booksByCategory.remove(book.getCategory());
            }
        }
        
        // Remove from author index
        Set<Book> authorBooks = booksByAuthor.get(book.getAuthor());
        if (authorBooks != null) {
            authorBooks.remove(book);
            if (authorBooks.isEmpty()) {
                booksByAuthor.remove(book.getAuthor());
            }
        }
        
        // Remove waiting queue
        waitingQueues.remove(isbn);
        
        return true;
    }
    
    // ==================== MEMBER OPERATIONS ====================
    
    /**
     * Adds a new member to the library
     * 
     * @param member Member to add
     * @return true if member was added successfully
     */
    public boolean addMember(Member member) {
        if (member == null || member.getMemberId() == null) {
            return false;
        }
        
        members.put(member.getMemberId(), member);
        return true;
    }
    
    /**
     * Retrieves a member by their ID
     * 
     * @param memberId Member ID to search for
     * @return Member object or null if not found
     */
    public Member getMemberById(String memberId) {
        return members.get(memberId);
    }
    
    /**
     * Gets all members in the library
     * 
     * @return Collection of all members
     */
    public Collection<Member> getAllMembers() {
        return new ArrayList<>(members.values());
    }
    
    /**
     * Searches members by name or email using streams
     * 
     * @param searchTerm Term to search in name or email
     * @return List of matching members sorted by name
     */
    public List<Member> searchMembers(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return members.values().stream().sorted().collect(Collectors.toList());
        }
        
        String lowerSearchTerm = searchTerm.toLowerCase();
        return members.values().stream()
                .filter(member -> 
                    (member.getName() != null && member.getName().toLowerCase().contains(lowerSearchTerm)) ||
                    (member.getEmail() != null && member.getEmail().toLowerCase().contains(lowerSearchTerm)))
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Updates an existing member
     * 
     * @param member Updated member object
     * @return true if update was successful
     */
    public boolean updateMember(Member member) {
        if (member == null || member.getMemberId() == null || !members.containsKey(member.getMemberId())) {
            return false;
        }
        
        members.put(member.getMemberId(), member);
        return true;
    }
    
    /**
     * Removes a member from the library
     * Only allows removal if member has no active borrowings
     * 
     * @param memberId ID of member to remove
     * @return true if member was removed successfully
     */
    public boolean removeMember(String memberId) {
        Member member = members.get(memberId);
        if (member == null) {
            return false;
        }
        
        // Check if member has active borrowings
        if (member.getCurrentBorrowedCount() > 0) {
            return false; // Cannot remove member with active borrowings
        }
        
        members.remove(memberId);
        return true;
    }
    
    // ==================== TRANSACTION OPERATIONS ====================
    
    /**
     * Creates a new borrowing transaction
     * Handles book availability, member limits, and queue management
     * 
     * @param bookIsbn ISBN of book to borrow
     * @param memberId ID of borrowing member
     * @return Transaction object if successful, null otherwise
     */
    public Transaction createTransaction(String bookIsbn, String memberId) {
        Book book = books.get(bookIsbn);
        Member member = members.get(memberId);
        
        if (book == null || member == null || !member.isActive()) {
            return null;
        }
        
        // Check if member can borrow more books
        if (!member.canBorrowMoreBooks()) {
            return null;
        }
        
        // Check if book is available
        if (!book.isAvailable() || !book.borrowBook()) {
            // Add to waiting queue if book is not available
            waitingQueues.computeIfAbsent(bookIsbn, k -> new LinkedList<>()).offer(memberId);
            return null;
        }
        
        // Create transaction
        String transactionId = "TXN" + String.format("%06d", transactionCounter++);
        int borrowingPeriod = member.getMembershipType().getBorrowingPeriodDays();
        
        Transaction transaction = new Transaction(transactionId, bookIsbn, memberId, borrowingPeriod);
        transaction.setBookTitle(book.getTitle());
        transaction.setMemberName(member.getName());
        
        // Update member's borrowed books
        member.borrowBook(bookIsbn);
        
        // Store transaction
        transactions.add(transaction);
        activeTransactions.put(transactionId, transaction);
        
        return transaction;
    }
    
    /**
     * Processes the return of a borrowed book
     * Calculates fines and manages waiting queue
     * 
     * @param transactionId ID of transaction to complete
     * @return Fine amount calculated for the return
     */
    public double returnBook(String transactionId) {
        Transaction transaction = activeTransactions.get(transactionId);
        if (transaction == null) {
            return -1; // Transaction not found
        }
        
        Book book = books.get(transaction.getBookIsbn());
        Member member = members.get(transaction.getMemberId());
        
        if (book == null || member == null) {
            return -1;
        }
        
        // Process return and calculate fine
        MembershipType membershipType = member.getMembershipType();
        double baseFinePerDay = 1.0; // Base fine of $1 per day
        double fine = transaction.processReturn(baseFinePerDay, membershipType.getFineRateMultiplier());
        
        // Update member's fine and borrowed books
        if (fine > 0) {
            member.addFine(fine);
        }
        member.returnBook(transaction.getBookIsbn());
        
        // Return book to inventory
        book.returnBook();
        
        // Remove from active transactions
        activeTransactions.remove(transactionId);
        
        // Process waiting queue
        processWaitingQueue(transaction.getBookIsbn());
        
        return fine;
    }
    
    /**
     * Processes waiting queue when a book becomes available
     * Automatically creates transaction for next member in queue
     * 
     * @param bookIsbn ISBN of the available book
     */
    private void processWaitingQueue(String bookIsbn) {
        Queue<String> queue = waitingQueues.get(bookIsbn);
        if (queue == null || queue.isEmpty()) {
            return;
        }
        
        Book book = books.get(bookIsbn);
        if (book == null || !book.isAvailable()) {
            return;
        }
        
        // Try to issue book to next member in queue
        while (!queue.isEmpty() && book.isAvailable()) {
            String nextMemberId = queue.poll();
            Member nextMember = members.get(nextMemberId);
            
            if (nextMember != null && nextMember.isActive() && nextMember.canBorrowMoreBooks()) {
                // Create transaction for waiting member
                createTransaction(bookIsbn, nextMemberId);
                break;
            }
        }
    }
    
    /**
     * Gets all transactions for a specific member
     * 
     * @param memberId Member ID to get transactions for
     * @return List of transactions sorted by date
     */
    public List<Transaction> getMemberTransactions(String memberId) {
        return transactions.stream()
                .filter(t -> memberId.equals(t.getMemberId()))
                .sorted()
                .collect(Collectors.toList());
    }
    
    /**
     * Gets all active transactions (currently borrowed books)
     * 
     * @return Collection of active transactions
     */
    public Collection<Transaction> getActiveTransactions() {
        return new ArrayList<>(activeTransactions.values());
    }
    
    /**
     * Gets all overdue transactions
     * 
     * @return List of overdue transactions
     */
    public List<Transaction> getOverdueTransactions() {
        return activeTransactions.values().stream()
                .filter(Transaction::isOverdue)
                .sorted(Comparator.comparing(Transaction::getDueDate))
                .collect(Collectors.toList());
    }
    
    /**
     * Gets transaction history within a date range
     * 
     * @param startDate Start date for filtering
     * @param endDate End date for filtering
     * @return List of transactions within the date range
     */
    public List<Transaction> getTransactionHistory(LocalDate startDate, LocalDate endDate) {
        return transactions.stream()
                .filter(t -> !t.getIssueDate().isBefore(startDate) && !t.getIssueDate().isAfter(endDate))
                .sorted()
                .collect(Collectors.toList());
    }
    
    // ==================== UTILITY METHODS ====================
    
    /**
     * Gets library statistics for reporting
     * 
     * @return Map containing various statistics
     */
    public Map<String, Object> getLibraryStatistics() {
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalBooks", books.size());
        stats.put("totalMembers", members.size());
        stats.put("totalTransactions", transactions.size());
        stats.put("activeTransactions", activeTransactions.size());
        stats.put("overdueTransactions", getOverdueTransactions().size());
        stats.put("availableBooks", getAvailableBooks().size());
        stats.put("totalCategories", booksByCategory.size());
        
        return stats;
    }
    
    /**
     * Clears all data from the repository
     * Used for testing or system reset
     */
    public void clearAllData() {
        books.clear();
        members.clear();
        transactions.clear();
        booksByCategory.clear();
        booksByAuthor.clear();
        activeTransactions.clear();
        waitingQueues.clear();
        overdueQueue.clear();
        transactionCounter = 1;
    }
}
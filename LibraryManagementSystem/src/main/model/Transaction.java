package main.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Objects;

/**
 * Transaction entity representing a book borrowing transaction
 * 
 * This class tracks the complete lifecycle of a book borrowing transaction
 * including issue date, due date, return date, and fine calculations.
 * Used in ArrayList for maintaining chronological order of transactions.
 */
public class Transaction implements Serializable, Comparable<Transaction> {
    
    // Unique transaction identifier
    private String transactionId;
    
    // ISBN of the borrowed book
    private String bookIsbn;
    
    // ID of the member who borrowed the book
    private String memberId;
    
    // Date when the book was issued
    private LocalDate issueDate;
    
    // Date when the book is due for return
    private LocalDate dueDate;
    
    // Date when the book was actually returned (null if not returned)
    private LocalDate returnDate;
    
    // Current status of the transaction
    private TransactionStatus status;
    
    // Fine amount calculated for this transaction
    private double fineAmount;
    
    // Additional notes or comments about the transaction
    private String notes;
    
    // Book title for display purposes (denormalized for performance)
    private String bookTitle;
    
    // Member name for display purposes (denormalized for performance)
    private String memberName;
    
    /**
     * Default constructor initializing basic values
     */
    public Transaction() {
        this.issueDate = LocalDate.now();
        this.status = TransactionStatus.ISSUED;
        this.fineAmount = 0.0;
    }
    
    /**
     * Constructor for creating a new borrowing transaction
     * 
     * @param transactionId Unique transaction identifier
     * @param bookIsbn ISBN of the book being borrowed
     * @param memberId ID of the borrowing member
     * @param borrowingPeriodDays Number of days the book can be kept
     */
    public Transaction(String transactionId, String bookIsbn, String memberId, int borrowingPeriodDays) {
        this();
        this.transactionId = transactionId;
        this.bookIsbn = bookIsbn;
        this.memberId = memberId;
        this.dueDate = issueDate.plusDays(borrowingPeriodDays);
    }
    
    /**
     * Complete constructor with all transaction details
     * 
     * @param transactionId Unique transaction identifier
     * @param bookIsbn ISBN of the book
     * @param memberId ID of the member
     * @param issueDate Date of issue
     * @param dueDate Due date for return
     * @param bookTitle Title of the book
     * @param memberName Name of the member
     */
    public Transaction(String transactionId, String bookIsbn, String memberId,
                      LocalDate issueDate, LocalDate dueDate, String bookTitle, String memberName) {
        this.transactionId = transactionId;
        this.bookIsbn = bookIsbn;
        this.memberId = memberId;
        this.issueDate = issueDate;
        this.dueDate = dueDate;
        this.bookTitle = bookTitle;
        this.memberName = memberName;
        this.status = TransactionStatus.ISSUED;
        this.fineAmount = 0.0;
    }
    
    /**
     * Processes the return of the book
     * Updates return date, status, and calculates fine if overdue
     * 
     * @param baseFinePerDay Base fine amount per day
     * @param fineMultiplier Multiplier based on membership type
     * @return calculated fine amount
     */
    public double processReturn(double baseFinePerDay, double fineMultiplier) {
        this.returnDate = LocalDate.now();
        
        // Calculate fine if book is returned late
        if (returnDate.isAfter(dueDate)) {
            long overdueDays = ChronoUnit.DAYS.between(dueDate, returnDate);
            this.fineAmount = overdueDays * baseFinePerDay * fineMultiplier;
            this.status = TransactionStatus.RETURNED_LATE;
        } else {
            this.fineAmount = 0.0;
            this.status = TransactionStatus.RETURNED_ON_TIME;
        }
        
        return this.fineAmount;
    }
    
    /**
     * Checks if the transaction is currently overdue
     * 
     * @return true if book is overdue and not yet returned
     */
    public boolean isOverdue() {
        return status == TransactionStatus.ISSUED && LocalDate.now().isAfter(dueDate);
    }
    
    /**
     * Gets the number of days the book is overdue
     * 
     * @return number of overdue days, 0 if not overdue
     */
    public long getOverdueDays() {
        if (!isOverdue()) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dueDate, LocalDate.now());
    }
    
    /**
     * Calculates current fine amount for overdue book
     * 
     * @param baseFinePerDay Base fine per day
     * @param fineMultiplier Membership-based multiplier
     * @return current fine amount
     */
    public double calculateCurrentFine(double baseFinePerDay, double fineMultiplier) {
        if (!isOverdue()) {
            return 0.0;
        }
        return getOverdueDays() * baseFinePerDay * fineMultiplier;
    }
    
    /**
     * Renews the transaction by extending the due date
     * 
     * @param additionalDays Number of days to extend
     * @return true if renewal was successful
     */
    public boolean renewTransaction(int additionalDays) {
        if (status == TransactionStatus.ISSUED && !isOverdue()) {
            this.dueDate = this.dueDate.plusDays(additionalDays);
            return true;
        }
        return false;
    }
    
    /**
     * Marks transaction as lost
     * Updates status and may apply penalty fine
     * 
     * @param penaltyFine Fine amount for lost book
     */
    public void markAsLost(double penaltyFine) {
        this.status = TransactionStatus.LOST;
        this.fineAmount = penaltyFine;
        this.returnDate = LocalDate.now();
    }
    
    /**
     * Gets the duration the book was/has been borrowed
     * 
     * @return number of days borrowed
     */
    public long getBorrowedDuration() {
        LocalDate endDate = returnDate != null ? returnDate : LocalDate.now();
        return ChronoUnit.DAYS.between(issueDate, endDate);
    }
    
    /**
     * Natural ordering by issue date for chronological sorting
     * 
     * @param other Transaction to compare with
     * @return comparison result for sorting
     */
    @Override
    public int compareTo(Transaction other) {
        if (this.issueDate == null && other.issueDate == null) return 0;
        if (this.issueDate == null) return -1;
        if (other.issueDate == null) return 1;
        return this.issueDate.compareTo(other.issueDate);
    }
    
    /**
     * Equality check based on transaction ID
     * 
     * @param obj Object to compare with
     * @return true if transactions have same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Transaction that = (Transaction) obj;
        return Objects.equals(transactionId, that.transactionId);
    }
    
    /**
     * Hash code based on transaction ID
     * 
     * @return hash code of the transaction
     */
    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }
    
    /**
     * String representation for display purposes
     * 
     * @return formatted string with transaction details
     */
    @Override
    public String toString() {
        return String.format("Transaction{ID='%s', book='%s', member='%s', issued=%s, due=%s, status=%s, fine=%.2f}",
                transactionId, bookTitle != null ? bookTitle : bookIsbn, 
                memberName != null ? memberName : memberId, issueDate, dueDate, status, fineAmount);
    }
    
    // Getter and Setter methods
    
    public String getTransactionId() {
        return transactionId;
    }
    
    public void setTransactionId(String transactionId) {
        this.transactionId = transactionId;
    }
    
    public String getBookIsbn() {
        return bookIsbn;
    }
    
    public void setBookIsbn(String bookIsbn) {
        this.bookIsbn = bookIsbn;
    }
    
    public String getMemberId() {
        return memberId;
    }
    
    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }
    
    public LocalDate getIssueDate() {
        return issueDate;
    }
    
    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }
    
    public LocalDate getDueDate() {
        return dueDate;
    }
    
    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }
    
    public LocalDate getReturnDate() {
        return returnDate;
    }
    
    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }
    
    public TransactionStatus getStatus() {
        return status;
    }
    
    public void setStatus(TransactionStatus status) {
        this.status = status;
    }
    
    public double getFineAmount() {
        return fineAmount;
    }
    
    public void setFineAmount(double fineAmount) {
        this.fineAmount = Math.max(0, fineAmount);
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public String getBookTitle() {
        return bookTitle;
    }
    
    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }
    
    public String getMemberName() {
        return memberName;
    }
    
    public void setMemberName(String memberName) {
        this.memberName = memberName;
    }
}
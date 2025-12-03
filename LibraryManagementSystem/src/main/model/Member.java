package main.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Member entity representing a library member
 * 
 * This class models a library member with personal information,
 * membership details, and borrowing history. Uses HashSet to track
 * currently borrowed books for fast lookup operations
 */
public class Member implements Serializable, Comparable<Member> {
    
    // Unique member identification number
    private String memberId;
    
    // Member's full name for identification
    private String name;
    
    // Contact email address for notifications
    private String email;
    
    // Phone number for contact purposes
    private String phoneNumber;
    
    // Physical address of the member
    private String address;
    
    // Date when membership was created
    private LocalDate membershipDate;
    
    // Type of membership (REGULAR, PREMIUM, STUDENT, FACULTY)
    private MembershipType membershipType;
    
    // Current fine amount owed by the member
    private double fineAmount;
    
    // Set of ISBNs of currently borrowed books
    // Using HashSet for O(1) lookup when checking borrowed books
    private Set<String> borrowedBooks;
    
    // Maximum number of books this member can borrow simultaneously
    private int maxBooksAllowed;
    
    // Whether the member account is currently active
    private boolean isActive;
    
    // Total number of books borrowed throughout membership
    private int totalBooksBorrowed;
    
    /**
     * Default constructor initializing collections and default values
     */
    public Member() {
        this.borrowedBooks = new HashSet<>();
        this.membershipDate = LocalDate.now();
        this.membershipType = MembershipType.REGULAR;
        this.maxBooksAllowed = 3; // Default limit for regular members
        this.isActive = true;
        this.fineAmount = 0.0;
        this.totalBooksBorrowed = 0;
    }
    
    /**
     * Constructor with essential member information
     * 
     * @param memberId Unique member identifier
     * @param name Member's full name
     * @param email Contact email address
     * @param membershipType Type of membership
     */
    public Member(String memberId, String name, String email, MembershipType membershipType) {
        this();
        this.memberId = memberId;
        this.name = name;
        this.email = email;
        this.membershipType = membershipType;
        
        // Set borrowing limits based on membership type
        switch (membershipType) {
            case STUDENT:
                this.maxBooksAllowed = 5;
                break;
            case FACULTY:
                this.maxBooksAllowed = 10;
                break;
            case PREMIUM:
                this.maxBooksAllowed = 8;
                break;
            default:
                this.maxBooksAllowed = 3;
        }
    }
    
    /**
     * Complete constructor with all member details
     * 
     * @param memberId Unique member identifier
     * @param name Member's full name
     * @param email Contact email address
     * @param phoneNumber Contact phone number
     * @param address Physical address
     * @param membershipType Type of membership
     */
    public Member(String memberId, String name, String email, String phoneNumber,
                 String address, MembershipType membershipType) {
        this(memberId, name, email, membershipType);
        this.phoneNumber = phoneNumber;
        this.address = address;
    }
    
    /**
     * Attempts to borrow a book for this member
     * Checks if member can borrow more books and adds to borrowed set
     * 
     * @param isbn ISBN of the book to borrow
     * @return true if book was successfully borrowed, false otherwise
     */
    public boolean borrowBook(String isbn) {
        // Check if member is active and within borrowing limit
        if (!isActive) {
            return false;
        }
        
        if (borrowedBooks.size() >= maxBooksAllowed) {
            return false;
        }
        
        // Check if book is already borrowed by this member
        if (borrowedBooks.contains(isbn)) {
            return false;
        }
        
        // Add book to borrowed set and increment counter
        borrowedBooks.add(isbn);
        totalBooksBorrowed++;
        return true;
    }
    
    /**
     * Returns a borrowed book
     * Removes book from borrowed set
     * 
     * @param isbn ISBN of the book to return
     * @return true if book was successfully returned, false if not borrowed
     */
    public boolean returnBook(String isbn) {
        return borrowedBooks.remove(isbn);
    }
    
    /**
     * Checks if member has borrowed a specific book
     * 
     * @param isbn ISBN of the book to check
     * @return true if member has borrowed this book
     */
    public boolean hasBorrowedBook(String isbn) {
        return borrowedBooks.contains(isbn);
    }
    
    /**
     * Gets the number of books currently borrowed
     * 
     * @return number of currently borrowed books
     */
    public int getCurrentBorrowedCount() {
        return borrowedBooks.size();
    }
    
    /**
     * Checks if member can borrow more books
     * 
     * @return true if member can borrow more books
     */
    public boolean canBorrowMoreBooks() {
        return isActive && borrowedBooks.size() < maxBooksAllowed;
    }
    
    /**
     * Adds fine amount to member's account
     * 
     * @param amount Fine amount to add
     */
    public void addFine(double amount) {
        if (amount > 0) {
            this.fineAmount += amount;
        }
    }
    
    /**
     * Pays fine amount
     * 
     * @param amount Amount to pay
     * @return remaining fine amount after payment
     */
    public double payFine(double amount) {
        if (amount > 0 && amount <= fineAmount) {
            fineAmount -= amount;
        }
        return fineAmount;
    }
    
    /**
     * Checks if member has any outstanding fines
     * 
     * @return true if member has fines to pay
     */
    public boolean hasFines() {
        return fineAmount > 0;
    }
    
    /**
     * Deactivates member account
     * Typically used when member violates library rules
     */
    public void deactivateAccount() {
        this.isActive = false;
    }
    
    /**
     * Activates member account
     * Used to restore access after resolving issues
     */
    public void activateAccount() {
        this.isActive = true;
    }
    
    /**
     * Natural ordering by member name for sorting
     * 
     * @param other Member to compare with
     * @return comparison result for sorting
     */
    @Override
    public int compareTo(Member other) {
        if (this.name == null && other.name == null) return 0;
        if (this.name == null) return -1;
        if (other.name == null) return 1;
        return this.name.compareToIgnoreCase(other.name);
    }
    
    /**
     * Equality check based on member ID
     * 
     * @param obj Object to compare with
     * @return true if members have same ID
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Member member = (Member) obj;
        return Objects.equals(memberId, member.memberId);
    }
    
    /**
     * Hash code based on member ID for hash collections
     * 
     * @return hash code of the member
     */
    @Override
    public int hashCode() {
        return Objects.hash(memberId);
    }
    
    /**
     * String representation for display purposes
     * 
     * @return formatted string with member details
     */
    @Override
    public String toString() {
        return String.format("Member{ID='%s', name='%s', type=%s, borrowed=%d/%d, fine=%.2f, active=%s}",
                memberId, name, membershipType, borrowedBooks.size(), maxBooksAllowed, fineAmount, isActive);
    }
    
    // Getter and Setter methods
    
    public String getMemberId() {
        return memberId;
    }
    
    public void setMemberId(String memberId) {
        this.memberId = memberId;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    public String getPhoneNumber() {
        return phoneNumber;
    }
    
    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    
    public String getAddress() {
        return address;
    }
    
    public void setAddress(String address) {
        this.address = address;
    }
    
    public LocalDate getMembershipDate() {
        return membershipDate;
    }
    
    public void setMembershipDate(LocalDate membershipDate) {
        this.membershipDate = membershipDate;
    }
    
    public MembershipType getMembershipType() {
        return membershipType;
    }
    
    public void setMembershipType(MembershipType membershipType) {
        this.membershipType = membershipType;
        
        // Update borrowing limits when membership type changes
        switch (membershipType) {
            case STUDENT:
                this.maxBooksAllowed = 5;
                break;
            case FACULTY:
                this.maxBooksAllowed = 10;
                break;
            case PREMIUM:
                this.maxBooksAllowed = 8;
                break;
            default:
                this.maxBooksAllowed = 3;
        }
    }
    
    public double getFineAmount() {
        return fineAmount;
    }
    
    public void setFineAmount(double fineAmount) {
        this.fineAmount = Math.max(0, fineAmount);
    }
    
    public Set<String> getBorrowedBooks() {
        // Return defensive copy to prevent external modification
        return new HashSet<>(borrowedBooks);
    }
    
    public void setBorrowedBooks(Set<String> borrowedBooks) {
        this.borrowedBooks = borrowedBooks != null ? new HashSet<>(borrowedBooks) : new HashSet<>();
    }
    
    public int getMaxBooksAllowed() {
        return maxBooksAllowed;
    }
    
    public void setMaxBooksAllowed(int maxBooksAllowed) {
        this.maxBooksAllowed = Math.max(1, maxBooksAllowed);
    }
    
    public boolean isActive() {
        return isActive;
    }
    
    public void setActive(boolean active) {
        isActive = active;
    }
    
    public int getTotalBooksBorrowed() {
        return totalBooksBorrowed;
    }
    
    public void setTotalBooksBorrowed(int totalBooksBorrowed) {
        this.totalBooksBorrowed = Math.max(0, totalBooksBorrowed);
    }
}
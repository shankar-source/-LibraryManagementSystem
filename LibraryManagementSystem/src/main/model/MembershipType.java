package main.model;

/**
 * Enumeration defining different types of library memberships
 * 
 * Each membership type has different privileges and borrowing limits:
 * - REGULAR: Standard membership with basic privileges
 * - STUDENT: Enhanced privileges for students with extended borrowing
 * - FACULTY: Maximum privileges for faculty members
 * - PREMIUM: Paid membership with additional benefits
 */
public enum MembershipType {
    
    /**
     * Regular membership for general public
     * - Borrowing limit: 3 books
     * - Borrowing period: 14 days
     * - Fine rate: Standard
     */
    REGULAR("Regular Member", 3, 14, 1.0),
    
    /**
     * Student membership for enrolled students
     * - Borrowing limit: 5 books
     * - Borrowing period: 21 days
     * - Fine rate: Reduced (50% of standard)
     */
    STUDENT("Student Member", 5, 21, 0.5),
    
    /**
     * Faculty membership for teaching staff
     * - Borrowing limit: 10 books
     * - Borrowing period: 30 days
     * - Fine rate: Minimal (25% of standard)
     */
    FACULTY("Faculty Member", 10, 30, 0.25),
    
    /**
     * Premium membership with enhanced benefits
     * - Borrowing limit: 8 books
     * - Borrowing period: 28 days
     * - Fine rate: Reduced (75% of standard)
     */
    PREMIUM("Premium Member", 8, 28, 0.75);
    
    // Display name for the membership type
    private final String displayName;
    
    // Maximum number of books that can be borrowed simultaneously
    private final int maxBooks;
    
    // Number of days books can be kept before they become overdue
    private final int borrowingPeriodDays;
    
    // Fine rate multiplier (1.0 = standard rate, 0.5 = half rate, etc.)
    private final double fineRateMultiplier;
    
    /**
     * Constructor for membership type enum
     * 
     * @param displayName Human-readable name for the membership
     * @param maxBooks Maximum borrowing limit
     * @param borrowingPeriodDays Days before book becomes overdue
     * @param fineRateMultiplier Multiplier for fine calculation
     */
    MembershipType(String displayName, int maxBooks, int borrowingPeriodDays, double fineRateMultiplier) {
        this.displayName = displayName;
        this.maxBooks = maxBooks;
        this.borrowingPeriodDays = borrowingPeriodDays;
        this.fineRateMultiplier = fineRateMultiplier;
    }
    
    /**
     * Gets the display name for this membership type
     * 
     * @return human-readable membership name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Gets the maximum number of books this membership can borrow
     * 
     * @return maximum borrowing limit
     */
    public int getMaxBooks() {
        return maxBooks;
    }
    
    /**
     * Gets the borrowing period in days for this membership
     * 
     * @return number of days before book becomes overdue
     */
    public int getBorrowingPeriodDays() {
        return borrowingPeriodDays;
    }
    
    /**
     * Gets the fine rate multiplier for this membership
     * 
     * @return multiplier for fine calculation
     */
    public double getFineRateMultiplier() {
        return fineRateMultiplier;
    }
    
    /**
     * Calculates the fine amount for overdue days
     * 
     * @param overdueDays Number of days the book is overdue
     * @param baseFinePerDay Base fine amount per day
     * @return calculated fine amount
     */
    public double calculateFine(int overdueDays, double baseFinePerDay) {
        if (overdueDays <= 0) {
            return 0.0;
        }
        return overdueDays * baseFinePerDay * fineRateMultiplier;
    }
    
    /**
     * Checks if this membership type has premium benefits
     * 
     * @return true if membership has enhanced privileges
     */
    public boolean isPremiumMembership() {
        return this == FACULTY || this == PREMIUM;
    }
    
    /**
     * Checks if this membership type gets fine discounts
     * 
     * @return true if membership gets reduced fines
     */
    public boolean hasFineDiscount() {
        return fineRateMultiplier < 1.0;
    }
    
    /**
     * String representation showing membership details
     * 
     * @return formatted string with membership information
     */
    @Override
    public String toString() {
        return String.format("%s (Max Books: %d, Period: %d days, Fine Rate: %.0f%%)",
                displayName, maxBooks, borrowingPeriodDays, fineRateMultiplier * 100);
    }
}
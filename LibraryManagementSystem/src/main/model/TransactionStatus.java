package main.model;

/**
 * Enumeration defining the possible states of a library transaction
 * 
 * This enum tracks the lifecycle of a book borrowing transaction
 * from initial issue through various possible completion states
 */
public enum TransactionStatus {
    
    /**
     * Book has been issued to member and is currently borrowed
     * This is the initial state when a book is checked out
     */
    ISSUED("Book Issued", "The book is currently borrowed by the member"),
    
    /**
     * Book was returned on or before the due date
     * No fine is applicable for this transaction
     */
    RETURNED_ON_TIME("Returned On Time", "Book was returned within the due date"),
    
    /**
     * Book was returned after the due date
     * Fine has been calculated and applied to the member's account
     */
    RETURNED_LATE("Returned Late", "Book was returned after the due date with applicable fine"),
    
    /**
     * Book has been reported as lost by the member or library
     * Replacement cost or penalty fine has been applied
     */
    LOST("Book Lost", "Book has been reported as lost"),
    
    /**
     * Book was damaged during the borrowing period
     * Damage assessment and fine may be applicable
     */
    DAMAGED("Book Damaged", "Book was returned in damaged condition"),
    
    /**
     * Transaction was cancelled before book was actually issued
     * This might happen due to book unavailability or member issues
     */
    CANCELLED("Transaction Cancelled", "Transaction was cancelled before book issue"),
    
    /**
     * Book was renewed for an extended period
     * Due date has been updated with new return date
     */
    RENEWED("Book Renewed", "Borrowing period has been extended");
    
    // Display name for the status
    private final String displayName;
    
    // Detailed description of what this status means
    private final String description;
    
    /**
     * Constructor for transaction status enum
     * 
     * @param displayName Human-readable name for the status
     * @param description Detailed explanation of the status
     */
    TransactionStatus(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }
    
    /**
     * Gets the display name for this status
     * 
     * @return human-readable status name
     */
    public String getDisplayName() {
        return displayName;
    }
    
    /**
     * Gets the detailed description of this status
     * 
     * @return description explaining what this status means
     */
    public String getDescription() {
        return description;
    }
    
    /**
     * Checks if this status indicates an active borrowing
     * 
     * @return true if book is still with the member
     */
    public boolean isActiveBorrowing() {
        return this == ISSUED || this == RENEWED;
    }
    
    /**
     * Checks if this status indicates the transaction is completed
     * 
     * @return true if transaction has reached a final state
     */
    public boolean isCompleted() {
        return this == RETURNED_ON_TIME || this == RETURNED_LATE || 
               this == LOST || this == DAMAGED || this == CANCELLED;
    }
    
    /**
     * Checks if this status indicates a fine may be applicable
     * 
     * @return true if status typically involves fines
     */
    public boolean mayHaveFine() {
        return this == RETURNED_LATE || this == LOST || this == DAMAGED;
    }
    
    /**
     * Checks if the book needs to be returned to library inventory
     * 
     * @return true if book should be marked as available
     */
    public boolean shouldReturnToInventory() {
        return this == RETURNED_ON_TIME || this == RETURNED_LATE || this == CANCELLED;
    }
    
    /**
     * Gets the next possible statuses from current status
     * Used for validating status transitions
     * 
     * @return array of valid next statuses
     */
    public TransactionStatus[] getValidNextStatuses() {
        switch (this) {
            case ISSUED:
                return new TransactionStatus[]{RETURNED_ON_TIME, RETURNED_LATE, LOST, DAMAGED, RENEWED, CANCELLED};
            case RENEWED:
                return new TransactionStatus[]{RETURNED_ON_TIME, RETURNED_LATE, LOST, DAMAGED};
            case RETURNED_ON_TIME:
            case RETURNED_LATE:
            case LOST:
            case DAMAGED:
            case CANCELLED:
                return new TransactionStatus[]{}; // Final states - no transitions allowed
            default:
                return new TransactionStatus[]{};
        }
    }
    
    /**
     * Checks if transition to another status is valid
     * 
     * @param newStatus The status to transition to
     * @return true if transition is allowed
     */
    public boolean canTransitionTo(TransactionStatus newStatus) {
        TransactionStatus[] validStatuses = getValidNextStatuses();
        for (TransactionStatus status : validStatuses) {
            if (status == newStatus) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * String representation showing status name and description
     * 
     * @return formatted string with status information
     */
    @Override
    public String toString() {
        return displayName + " - " + description;
    }
}
package main.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Book entity representing a book in the library system
 * 
 * This class models a physical book with all necessary attributes
 * for library management including ISBN for unique identification,
 * publication details, and availability status
 * 
 * Uses Serializable for data persistence and implements Comparable
 * for natural ordering by title
 */
public class Book implements Serializable, Comparable<Book> {
    
    // Unique identifier for the book following ISBN-13 standard
    private String isbn;
    
    // Book title for display and search purposes
    private String title;
    
    // Author name for cataloging and search functionality
    private String author;
    
    // Category for organizing books (Fiction, Science, History, etc.)
    private String category;
    
    // Publication date for tracking book age and editions
    private LocalDate publicationDate;
    
    // Current availability status in the library
    private boolean isAvailable;
    
    // Total number of copies owned by the library
    private int totalCopies;
    
    // Number of copies currently available for borrowing
    private int availableCopies;
    
    // Publisher information for complete book details
    private String publisher;
    
    // Number of pages for book information
    private int pages;
    
    // Book description or summary
    private String description;
    
    /**
     * Default constructor for creating empty book objects
     * Initializes availability to true and copies to 1
     */
    public Book() {
        this.isAvailable = true;
        this.totalCopies = 1;
        this.availableCopies = 1;
    }
    
    /**
     * Constructor with essential book information
     * 
     * @param isbn Unique ISBN identifier
     * @param title Book title
     * @param author Author name
     * @param category Book category
     */
    public Book(String isbn, String title, String author, String category) {
        this();
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
    }
    
    /**
     * Complete constructor with all book details
     * 
     * @param isbn Unique ISBN identifier
     * @param title Book title
     * @param author Author name
     * @param category Book category
     * @param publicationDate Date of publication
     * @param totalCopies Total copies owned
     * @param publisher Publisher name
     * @param pages Number of pages
     * @param description Book description
     */
    public Book(String isbn, String title, String author, String category,
               LocalDate publicationDate, int totalCopies, String publisher,
               int pages, String description) {
        this.isbn = isbn;
        this.title = title;
        this.author = author;
        this.category = category;
        this.publicationDate = publicationDate;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
        this.isAvailable = totalCopies > 0;
        this.publisher = publisher;
        this.pages = pages;
        this.description = description;
    }
    
    /**
     * Borrows one copy of the book
     * Decreases available copies and updates availability status
     * 
     * @return true if book was successfully borrowed, false if no copies available
     */
    public boolean borrowBook() {
        if (availableCopies > 0) {
            availableCopies--;
            isAvailable = availableCopies > 0;
            return true;
        }
        return false;
    }
    
    /**
     * Returns one copy of the book
     * Increases available copies and updates availability status
     * 
     * @return true if book was successfully returned
     */
    public boolean returnBook() {
        if (availableCopies < totalCopies) {
            availableCopies++;
            isAvailable = true;
            return true;
        }
        return false;
    }
    
    /**
     * Checks if the book matches search criteria
     * Performs case-insensitive search across title, author, and category
     * 
     * @param searchTerm The term to search for
     * @return true if book matches the search term
     */
    public boolean matchesSearch(String searchTerm) {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return true;
        }
        
        String lowerSearchTerm = searchTerm.toLowerCase();
        return (title != null && title.toLowerCase().contains(lowerSearchTerm)) ||
               (author != null && author.toLowerCase().contains(lowerSearchTerm)) ||
               (category != null && category.toLowerCase().contains(lowerSearchTerm)) ||
               (isbn != null && isbn.toLowerCase().contains(lowerSearchTerm));
    }
    
    /**
     * Natural ordering by book title for sorting in collections
     * 
     * @param other Book to compare with
     * @return negative, zero, or positive integer for ordering
     */
    @Override
    public int compareTo(Book other) {
        if (this.title == null && other.title == null) return 0;
        if (this.title == null) return -1;
        if (other.title == null) return 1;
        return this.title.compareToIgnoreCase(other.title);
    }
    
    /**
     * Equality check based on ISBN as unique identifier
     * 
     * @param obj Object to compare with
     * @return true if books have same ISBN
     */
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        Book book = (Book) obj;
        return Objects.equals(isbn, book.isbn);
    }
    
    /**
     * Hash code based on ISBN for use in hash-based collections
     * 
     * @return hash code of the book
     */
    @Override
    public int hashCode() {
        return Objects.hash(isbn);
    }
    
    /**
     * String representation of the book for display purposes
     * 
     * @return formatted string with book details
     */
    @Override
    public String toString() {
        return String.format("Book{ISBN='%s', title='%s', author='%s', category='%s', available=%d/%d}",
                isbn, title, author, category, availableCopies, totalCopies);
    }
    
    // Getter and Setter methods for all properties
    
    public String getIsbn() {
        return isbn;
    }
    
    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getAuthor() {
        return author;
    }
    
    public void setAuthor(String author) {
        this.author = author;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public LocalDate getPublicationDate() {
        return publicationDate;
    }
    
    public void setPublicationDate(LocalDate publicationDate) {
        this.publicationDate = publicationDate;
    }
    
    public boolean isAvailable() {
        return isAvailable;
    }
    
    public void setAvailable(boolean available) {
        isAvailable = available;
    }
    
    public int getTotalCopies() {
        return totalCopies;
    }
    
    public void setTotalCopies(int totalCopies) {
        this.totalCopies = totalCopies;
        // Ensure available copies don't exceed total copies
        if (this.availableCopies > totalCopies) {
            this.availableCopies = totalCopies;
        }
        this.isAvailable = this.availableCopies > 0;
    }
    
    public int getAvailableCopies() {
        return availableCopies;
    }
    
    public void setAvailableCopies(int availableCopies) {
        this.availableCopies = Math.max(0, Math.min(availableCopies, totalCopies));
        this.isAvailable = this.availableCopies > 0;
    }
    
    public String getPublisher() {
        return publisher;
    }
    
    public void setPublisher(String publisher) {
        this.publisher = publisher;
    }
    
    public int getPages() {
        return pages;
    }
    
    public void setPages(int pages) {
        this.pages = pages;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
}
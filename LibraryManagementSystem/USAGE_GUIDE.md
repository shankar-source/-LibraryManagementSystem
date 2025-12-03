# Library Management System - Usage Guide

## 🚀 Quick Start

### Prerequisites
- Java 8 or higher installed
- Command prompt or terminal access

### Running the Application

#### Option 1: Using Batch Files (Windows)
```bash
# Compile and run in one step
run.bat

# Or compile first, then run
compile.bat
java -cp bin main.LibraryApp
```

#### Option 2: Manual Compilation
```bash
# Create bin directory
mkdir bin

# Compile all Java files
javac -d bin src/main/*.java src/main/model/*.java src/main/service/*.java src/main/repository/*.java

# Run the application
java -cp bin main.LibraryApp
```

## 📚 Application Features

### 1. Book Management
- **Add New Book**: Register books with ISBN, title, author, category
- **Search Books**: Multi-criteria search across all book fields
- **View by Category**: Browse books organized by categories
- **Update Book**: Modify book information
- **Remove Book**: Delete books (only if not borrowed)

### 2. Member Management
- **Register Member**: Add new library members with different membership types
- **Search Members**: Find members by name or email
- **View Member Details**: Complete member profile with borrowing history
- **Update Member**: Modify member information
- **Pay Fines**: Process fine payments

### 3. Transaction Management
- **Issue Book**: Borrow books with automatic validation
- **Return Book**: Process returns with fine calculation
- **Renew Book**: Extend borrowing period
- **View Active Transactions**: See all currently borrowed books
- **View Overdue**: Priority list of overdue books

### 4. Reports & Analytics
- **Library Statistics**: Comprehensive system overview
- **Most Borrowed Books**: Popular books analysis
- **Most Active Members**: Member activity ranking
- **Daily Reports**: Date-specific transaction analysis

### 5. Collection Framework Demo
- **HashMap Performance**: O(1) operations demonstration
- **TreeMap Sorting**: Automatic sorting capabilities
- **List Comparison**: ArrayList vs LinkedList performance
- **Set Comparison**: HashSet vs TreeSet differences
- **PriorityQueue**: Priority-based processing
- **Operations Summary**: Complete collection usage overview

## 🎯 Sample Usage Scenarios

### Scenario 1: Adding a New Book
1. Select "Book Management" from main menu
2. Choose "Add New Book"
3. Enter book details:
   - ISBN: 978-0134685991
   - Title: Effective Java
   - Author: Joshua Bloch
   - Category: Programming
   - Publisher: Addison-Wesley
   - Total Copies: 3
   - Pages: 412
   - Description: Best practices for Java programming

### Scenario 2: Registering a Member
1. Select "Member Management" from main menu
2. Choose "Register New Member"
3. Enter member details:
   - Member ID: M001
   - Name: John Doe
   - Email: john.doe@email.com
   - Phone: 555-0101
   - Address: 123 Main St
   - Membership Type: STUDENT (for 5 books, 21 days)

### Scenario 3: Borrowing a Book
1. Select "Transaction Management" from main menu
2. Choose "Issue Book"
3. Enter:
   - Book ISBN: 978-0134685991
   - Member ID: M001
4. System validates and creates transaction

### Scenario 4: Returning a Book
1. Select "Transaction Management" from main menu
2. Choose "Return Book"
3. Enter Transaction ID (e.g., TXN000001)
4. System calculates fine if overdue

## 🔧 Collection Framework Usage

### HashMap Operations (O(1) Performance)
```java
// Book storage - instant lookup by ISBN
books.get("978-0134685991")          // O(1) retrieval
books.put(isbn, bookObject)          // O(1) insertion
books.containsKey(isbn)              // O(1) existence check
```

### TreeMap Operations (Sorted Access)
```java
// Category organization - automatic sorting
categories.get("Programming")         // O(log n) retrieval
categories.keySet()                  // Sorted category names
```

### ArrayList Operations (Indexed Access)
```java
// Transaction history - chronological order
transactions.get(index)              // O(1) indexed access
transactions.add(transaction)        // O(1) append
```

### LinkedList Operations (Queue Management)
```java
// Waiting queues - FIFO operations
waitingQueue.offer(memberId)         // O(1) enqueue
waitingQueue.poll()                  // O(1) dequeue
```

### HashSet Operations (Fast Lookup)
```java
// Member's borrowed books - duplicate prevention
borrowedBooks.contains(isbn)         // O(1) check
borrowedBooks.add(isbn)              // O(1) addition
```

### PriorityQueue Operations (Priority Management)
```java
// Overdue management - automatic sorting by due date
overdueQueue.offer(transaction)      // O(log n) insertion
overdueQueue.poll()                  // O(log n) removal of highest priority
```

## 📊 Performance Characteristics

| Operation | Collection Type | Time Complexity | Use Case |
|-----------|----------------|-----------------|----------|
| Book Lookup | HashMap | O(1) | Find book by ISBN |
| Category Browse | TreeMap | O(log n) | Sorted category access |
| Transaction History | ArrayList | O(n) | Chronological records |
| Queue Management | LinkedList | O(1) | FIFO waiting lists |
| Borrowed Check | HashSet | O(1) | Member's book verification |
| Overdue Priority | PriorityQueue | O(log n) | Priority processing |

## 🎓 Learning Objectives

### Collection Framework Concepts Demonstrated
1. **HashMap**: Hash table implementation for O(1) operations
2. **TreeMap**: Red-black tree for sorted key-value pairs
3. **ArrayList**: Dynamic array with indexed access
4. **LinkedList**: Doubly-linked list for queue operations
5. **HashSet**: Hash table for unique elements
6. **TreeSet**: Red-black tree for sorted unique elements
7. **PriorityQueue**: Binary heap for priority-based processing

### Real-World Applications
- **Library Systems**: Book and member management
- **E-commerce**: Product catalogs and user accounts
- **Banking**: Transaction processing and account management
- **Healthcare**: Patient records and appointment scheduling
- **Education**: Student information and course management

## 🐛 Troubleshooting

### Common Issues

#### Compilation Errors
```bash
# Ensure Java is installed
java -version

# Check JAVA_HOME environment variable
echo %JAVA_HOME%

# Verify file paths are correct
dir src\main\*.java
```

#### Runtime Errors
```bash
# ClassNotFoundException
# Ensure bin directory contains compiled classes
dir bin\main\*.class

# OutOfMemoryError
# Increase heap size if handling large datasets
java -Xmx512m -cp bin main.LibraryApp
```

#### Input Validation
- ISBN must be unique and non-empty
- Member ID must be unique and non-empty
- Email must contain @ and . characters
- Numeric fields must be positive integers
- Dates must be in YYYY-MM-DD format

## 📈 Extension Ideas

### Additional Features to Implement
1. **Data Persistence**: Save/load data to/from files
2. **Advanced Search**: Multi-field search with filters
3. **Reservation System**: Book reservation queue
4. **Fine Management**: Automated fine calculation
5. **Report Generation**: Export reports to CSV/PDF
6. **Multi-threading**: Concurrent user access
7. **GUI Interface**: Swing or JavaFX frontend
8. **Database Integration**: JDBC connectivity
9. **Web Interface**: REST API with Spring Boot
10. **Mobile App**: Android/iOS client

### Performance Optimizations
1. **Caching**: Frequently accessed data caching
2. **Indexing**: Additional search indexes
3. **Lazy Loading**: Load data on demand
4. **Connection Pooling**: Database connection management
5. **Batch Processing**: Bulk operations optimization

## 📝 Code Quality Features

### Design Patterns Used
- **Repository Pattern**: Data access abstraction
- **Service Layer Pattern**: Business logic separation
- **Factory Pattern**: Object creation (MembershipType)
- **Strategy Pattern**: Fine calculation strategies
- **Observer Pattern**: Event notification system

### Best Practices Implemented
- **Defensive Copying**: Prevent external modification
- **Input Validation**: Comprehensive parameter checking
- **Exception Handling**: Proper error management
- **Documentation**: Extensive code comments
- **Separation of Concerns**: Layered architecture
- **Type Safety**: Generic collections usage
- **Immutability**: Where appropriate for data integrity

---

**Happy Learning!** 🎉

This Library Management System demonstrates the power and flexibility of Java Collection Framework in building real-world applications. Explore different features, experiment with the code, and observe how different collection types optimize various operations.
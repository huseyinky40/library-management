# Class Diagram

GitHub draws these diagrams from the Mermaid code below.
Getters, `equals`, `hashCode` and `toString` are left out to keep the diagrams readable.

## 1. Main classes

```mermaid
classDiagram
    direction TB

    class Library {
        +withInMemoryStorage()$ Library
        +addItem(ItemType, String, String) LibraryItem
        +registerPatron(PatronType, String, String) Patron
        +borrow(String, String, LocalDate) Loan
        +returnItem(String, LocalDate) Loan
        +calculateOverdueFine(String, LocalDate) BigDecimal
        +payFine(String, BigDecimal) BigDecimal
        +findItem(String) LibraryItem
        +findPatron(String) Patron
    }

    class CatalogService {
        +addItem(ItemType, String, String) LibraryItem
        +findItem(String) LibraryItem
        +getAllItems() List~LibraryItem~
    }
    class PatronService {
        +registerPatron(PatronType, String, String) Patron
        +findPatron(String) Patron
        +getAllPatrons() List~Patron~
    }
    class LendingService {
        -int nextLoanNumber
        +borrow(String, String, LocalDate) Loan
        +returnItem(String, LocalDate) Loan
    }
    class FineService {
        +calculateOverdueFine(String, LocalDate) BigDecimal
        +payFine(String, BigDecimal) BigDecimal
    }

    Library --> CatalogService
    Library --> PatronService
    Library --> LendingService
    Library --> FineService

    class LibraryItemFactory {
        +create(ItemType, String, String) LibraryItem
    }
    class PatronFactory {
        +create(PatronType, String, String) Patron
    }
    CatalogService --> LibraryItemFactory
    PatronService --> PatronFactory

    class ItemRepository {
        <<interface>>
        +save(LibraryItem)
        +findById(String) LibraryItem
        +existsById(String) boolean
        +findAll() List~LibraryItem~
    }
    class PatronRepository {
        <<interface>>
        +save(Patron)
        +findById(String) Patron
        +existsById(String) boolean
        +findAll() List~Patron~
    }
    class LoanRepository {
        <<interface>>
        +save(Loan)
        +findById(String) Loan
        +findActiveLoansOf(String) List~Loan~
        +isItemOnLoan(String) boolean
        +findAll() List~Loan~
    }
    class InMemoryItemRepository
    class InMemoryPatronRepository
    class InMemoryLoanRepository
    ItemRepository <|.. InMemoryItemRepository
    PatronRepository <|.. InMemoryPatronRepository
    LoanRepository <|.. InMemoryLoanRepository

    CatalogService --> ItemRepository
    PatronService --> PatronRepository
    LendingService --> ItemRepository
    LendingService --> PatronRepository
    LendingService --> LoanRepository
    FineService --> LoanRepository
    FineService --> PatronRepository

    class FineCalculator {
        <<interface>>
        +calculateFine(Loan, LocalDate) BigDecimal
    }
    class DailyFineCalculator
    FineCalculator <|.. DailyFineCalculator
    LendingService --> FineCalculator
    FineService --> FineCalculator
```

## 2. Domain model

```mermaid
classDiagram
    direction TB

    class LibraryItem {
        <<abstract>>
        -String id
        -String title
        +getLoanPeriodDays()* int
        +getType()* ItemType
        +calculateDueDate(LocalDate) LocalDate
    }
    class Book {
        -int LOAN_PERIOD_DAYS = 21$
    }
    class Magazine {
        -int LOAN_PERIOD_DAYS = 14$
    }
    class Dvd {
        -int LOAN_PERIOD_DAYS = 7$
    }
    LibraryItem <|-- Book
    LibraryItem <|-- Magazine
    LibraryItem <|-- Dvd

    class ItemType {
        <<enumeration>>
        BOOK
        MAGAZINE
        DVD
    }

    class Patron {
        -String id
        -String name
        -BigDecimal unpaidFine
        +getBorrowingLimit() int
        +getDailyFine() BigDecimal
        +hasReachedBorrowingLimit(int) boolean
        +hasUnpaidFine() boolean
        +addFine(BigDecimal)
        +payFine(BigDecimal)
    }

    class PatronPolicy {
        <<interface>>
        +getType() PatronType
        +getBorrowingLimit() int
        +getDailyFine() BigDecimal
    }
    class StudentPolicy {
        limit 3, fine 1.00
    }
    class FacultyPolicy {
        limit 10, fine 0.50
    }
    PatronPolicy <|.. StudentPolicy
    PatronPolicy <|.. FacultyPolicy
    Patron --> "1" PatronPolicy : policy

    class PatronType {
        <<enumeration>>
        STUDENT
        FACULTY
    }

    class Loan {
        -String id
        -LocalDate borrowDate
        -LocalDate dueDate
        -LocalDate returnDate
        +markReturned(LocalDate)
        +isReturned() boolean
        +getOverdueDays(LocalDate) long
    }
    Loan --> "1" LibraryItem : item
    Loan --> "1" Patron : patron
```

## 3. Exceptions

All exceptions are unchecked: `LibraryException` extends `RuntimeException`.

```mermaid
classDiagram
    direction LR

    class RuntimeException
    class LibraryException {
        <<abstract>>
    }
    class EntityNotFoundException {
        <<abstract>>
    }
    RuntimeException <|-- LibraryException

    LibraryException <|-- EntityNotFoundException
    EntityNotFoundException <|-- ItemNotFoundException
    EntityNotFoundException <|-- PatronNotFoundException
    EntityNotFoundException <|-- LoanNotFoundException

    LibraryException <|-- DuplicateItemException
    LibraryException <|-- DuplicatePatronException
    LibraryException <|-- ItemNotAvailableException
    LibraryException <|-- BorrowLimitExceededException
    LibraryException <|-- OutstandingFineException
    LibraryException <|-- LoanAlreadyReturnedException
    LibraryException <|-- InvalidPaymentException
    LibraryException <|-- InvalidDateException
    LibraryException <|-- InvalidInputException
```

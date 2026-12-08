# Library Management — Advanced OOP Final Project

[![Tests](https://github.com/huseyinky40/library-management/actions/workflows/tests.yml/badge.svg)](https://github.com/huseyinky40/library-management/actions/workflows/tests.yml)

A small library lending system written as plain Java classes and JUnit 5 tests.
There is no `main` method and no user interface: **the unit tests are the only way the code runs.**

## What the library does

| Operation | Method on `Library` |
|---|---|
| Add an item | `addItem(ItemType, id, title)` |
| Register a patron | `registerPatron(PatronType, id, name)` |
| Borrow | `borrow(patronId, itemId, borrowDate)` |
| Return | `returnItem(loanId, returnDate)` |
| Calculate an overdue fine | `calculateOverdueFine(loanId, asOf)` |
| Pay a fine | `payFine(patronId, amount)` |

Every date is passed in as a `LocalDate` parameter; the code never reads the system clock.

## Rules

**Loan period depends on the item type**

| Item | Loan period |
|---|---|
| Book | 21 days |
| Magazine | 14 days |
| DVD | 7 days |

**Borrowing limit and daily fine depend on the patron type**

| Patron | Borrowing limit | Fine per late day |
|---|---|---|
| Student | 3 items | 1.00 |
| Faculty | 10 items | 0.50 |

Extra rules:

- An item can be lent to only one patron at a time.
- A patron with an unpaid fine cannot borrow until the fine is paid.
- A late return adds the fine to the patron's unpaid total.
- A payment must be more than zero and not more than the unpaid fine.

When an operation is not allowed, the code throws one of its own exceptions
(all extend `LibraryException`) with a clear message. It never returns `null`.

## Design patterns

| Pattern | Where |
|---|---|
| Strategy | `PatronPolicy` (student / faculty rules), `FineCalculator` (how fines are counted) |
| Factory | `LibraryItemFactory`, `PatronFactory` |
| Template Method | `LibraryItem.calculateDueDate` uses each subclass's `getLoanPeriodDays` |
| Repository | `ItemRepository`, `PatronRepository`, `LoanRepository` with in-memory versions |
| Facade | `Library` hides the four services behind one class |

The class diagram is in [docs/class-diagram.md](docs/class-diagram.md).
The final report is [Advanced OOP Final Report - Huseyin Kaya.docx](Advanced%20OOP%20Final%20Report%20-%20Huseyin%20Kaya.docx).

## Requirements

- Java 25 (JDK)
- No Maven installation needed: the Maven Wrapper (`mvnw`) downloads it.

## Running the tests

```bash
./mvnw test
```

Tests plus a coverage report (JaCoCo), written to `target/site/jacoco/index.html`:

```bash
./mvnw verify
```

GitHub Actions runs `./mvnw verify` on every push (see `.github/workflows/tests.yml`).
The coverage report of each run can be downloaded from the run page as `coverage-report`.

## Project layout

```
src/main/java/edu/library
├── Library.java        facade: the one entry point
├── exception/          LibraryException and its subclasses
├── model/
│   ├── item/           LibraryItem, Book, Magazine, Dvd, ItemType
│   ├── patron/         Patron, PatronType
│   └── loan/           Loan
├── policy/             PatronPolicy, StudentPolicy, FacultyPolicy
├── fine/               FineCalculator, DailyFineCalculator
├── factory/            LibraryItemFactory, PatronFactory
├── repository/         repository interfaces and in-memory versions
├── service/            CatalogService, PatronService, LendingService, FineService
└── validation/         Check: shared argument checks

src/test/java/edu/library   one test class for each class above
```

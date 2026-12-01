package edu.library;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.library.exception.BorrowLimitExceededException;
import edu.library.exception.DuplicateItemException;
import edu.library.exception.DuplicatePatronException;
import edu.library.exception.InvalidInputException;
import edu.library.exception.InvalidPaymentException;
import edu.library.exception.ItemNotAvailableException;
import edu.library.exception.ItemNotFoundException;
import edu.library.exception.LoanNotFoundException;
import edu.library.exception.OutstandingFineException;
import edu.library.exception.PatronNotFoundException;
import edu.library.model.item.ItemType;
import edu.library.model.item.LibraryItem;
import edu.library.model.loan.Loan;
import edu.library.model.patron.Patron;
import edu.library.model.patron.PatronType;

/**
 * Tests the whole system through its one entry point, the Library facade.
 */
class LibraryTest {

    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);

    private Library library;

    @BeforeEach
    void setUp() {
        library = Library.withInMemoryStorage();

        library.addItem(ItemType.BOOK, "B-1", "Dune");
        library.addItem(ItemType.MAGAZINE, "M-1", "Time");
        library.addItem(ItemType.DVD, "D-1", "Inception");

        library.registerPatron(PatronType.STUDENT, "P-1", "Ayşe");
        library.registerPatron(PatronType.FACULTY, "P-2", "Mehmet");
    }

    // ---------- addItem ----------

    @Test
    void addedItemCanBeFound() {
        LibraryItem item = library.addItem(ItemType.BOOK, "B-2", "Emma");

        assertEquals(item, library.findItem("B-2"));
    }

    @Test
    void addingItemWithUsedIdThrows() {
        assertThrows(DuplicateItemException.class, () -> library.addItem(ItemType.BOOK, "B-1", "Emma"));
    }

    @Test
    void findingUnknownItemThrows() {
        assertThrows(ItemNotFoundException.class, () -> library.findItem("X-9"));
    }

    // ---------- registerPatron ----------

    @Test
    void registeredPatronCanBeFound() {
        Patron patron = library.registerPatron(PatronType.STUDENT, "P-3", "Zeynep");

        assertEquals(patron, library.findPatron("P-3"));
    }

    @Test
    void registeringUsedIdThrows() {
        assertThrows(DuplicatePatronException.class,
                () -> library.registerPatron(PatronType.STUDENT, "P-1", "Zeynep"));
    }

    @Test
    void findingUnknownPatronThrows() {
        assertThrows(PatronNotFoundException.class, () -> library.findPatron("P-9"));
    }

    // ---------- borrow and returnItem ----------

    @Test
    void borrowGivesLoanWithDueDateOfTheItemType() {
        Loan loan = library.borrow("P-1", "M-1", NOV_1);

        assertEquals(LocalDate.of(2026, 11, 15), loan.getDueDate());   // magazine: 14 days
    }

    @Test
    void borrowingItemOnLoanThrows() {
        library.borrow("P-1", "B-1", NOV_1);

        assertThrows(ItemNotAvailableException.class, () -> library.borrow("P-2", "B-1", NOV_1));
    }

    @Test
    void returnItemClosesTheLoan() {
        Loan loan = library.borrow("P-1", "B-1", NOV_1);

        Loan returned = library.returnItem(loan.getId(), LocalDate.of(2026, 11, 20));

        assertTrue(returned.isReturned());
    }

    @Test
    void returningUnknownLoanThrows() {
        assertThrows(LoanNotFoundException.class, () -> library.returnItem("L-9", NOV_1));
    }

    // ---------- calculateOverdueFine and payFine ----------

    @Test
    void calculateOverdueFineOfLateLoan() {
        Loan loan = library.borrow("P-2", "D-1", NOV_1);   // faculty, DVD due Nov 8

        BigDecimal fine = library.calculateOverdueFine(loan.getId(), LocalDate.of(2026, 11, 14));   // 6 days late

        assertEquals(new BigDecimal("3.00"), fine);
    }

    @Test
    void calculatingFineOfUnknownLoanThrows() {
        assertThrows(LoanNotFoundException.class, () -> library.calculateOverdueFine("L-9", NOV_1));
    }

    @Test
    void payFineLowersTheUnpaidFine() {
        Loan loan = library.borrow("P-1", "D-1", NOV_1);
        library.returnItem(loan.getId(), LocalDate.of(2026, 11, 13));   // 5 days late -> 5.00

        BigDecimal stillUnpaid = library.payFine("P-1", new BigDecimal("3.00"));

        assertEquals(new BigDecimal("2.00"), stillUnpaid);
    }

    @Test
    void payingWithNoFineThrows() {
        assertThrows(InvalidPaymentException.class, () -> library.payFine("P-1", new BigDecimal("1.00")));
    }

    // ---------- a whole story, from borrowing to paying ----------

    @Test
    void lateStudentMustPayBeforeBorrowingAgain() {
        // Ayşe borrows a DVD and brings it back 3 days late
        Loan loan = library.borrow("P-1", "D-1", NOV_1);
        library.returnItem(loan.getId(), LocalDate.of(2026, 11, 11));
        assertEquals(new BigDecimal("3.00"), library.findPatron("P-1").getUnpaidFine());

        // she cannot borrow while the fine is unpaid
        assertThrows(OutstandingFineException.class,
                () -> library.borrow("P-1", "B-1", LocalDate.of(2026, 11, 12)));

        // after paying, she can borrow again
        library.payFine("P-1", new BigDecimal("3.00"));
        Loan next = library.borrow("P-1", "B-1", LocalDate.of(2026, 11, 12));

        assertFalse(next.isReturned());
    }

    @Test
    void studentLimitIsThreeButFacultyCanTakeMore() {
        library.addItem(ItemType.BOOK, "B-2", "Emma");
        library.borrow("P-1", "B-1", NOV_1);
        library.borrow("P-1", "B-2", NOV_1);
        library.borrow("P-1", "M-1", NOV_1);

        assertThrows(BorrowLimitExceededException.class, () -> library.borrow("P-1", "D-1", NOV_1));
        assertEquals("P-2", library.borrow("P-2", "D-1", NOV_1).getPatron().getId());
    }

    // ---------- constructor ----------

    @Test
    void libraryWithoutServiceCannotBeCreated() {
        InvalidInputException exception = assertThrows(
                InvalidInputException.class,
                () -> new Library(null, null, null, null)
        );

        assertEquals("Catalog service must not be null", exception.getMessage());
    }
}

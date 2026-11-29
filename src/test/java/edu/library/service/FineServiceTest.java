package edu.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.library.exception.InvalidDateException;
import edu.library.exception.InvalidInputException;
import edu.library.exception.InvalidPaymentException;
import edu.library.exception.LoanNotFoundException;
import edu.library.exception.PatronNotFoundException;
import edu.library.fine.DailyFineCalculator;
import edu.library.model.item.Dvd;
import edu.library.model.loan.Loan;
import edu.library.model.patron.Patron;
import edu.library.policy.StudentPolicy;
import edu.library.repository.InMemoryLoanRepository;
import edu.library.repository.InMemoryPatronRepository;
import edu.library.repository.LoanRepository;
import edu.library.repository.PatronRepository;

class FineServiceTest {

    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);

    private LoanRepository loans;
    private PatronRepository patrons;
    private FineService service;

    private Patron student;

    @BeforeEach
    void setUp() {
        loans = new InMemoryLoanRepository();
        patrons = new InMemoryPatronRepository();
        service = new FineService(loans, patrons, new DailyFineCalculator());

        student = new Patron("P-1", "Ayşe", new StudentPolicy());
        patrons.save(student);

        // a DVD borrowed on Nov 1, due Nov 8
        loans.save(new Loan("L-1", new Dvd("D-1", "Inception"), student, NOV_1));
    }

    // ---------- calculateOverdueFine ----------

    @Test
    void calculateOverdueFineOfLateLoan() {
        BigDecimal fine = service.calculateOverdueFine("L-1", LocalDate.of(2026, 11, 11));   // 3 days late

        assertEquals(new BigDecimal("3.00"), fine);
    }

    @Test
    void calculateOverdueFineOfLoanOnTimeIsZero() {
        BigDecimal fine = service.calculateOverdueFine("L-1", LocalDate.of(2026, 11, 8));

        assertEquals(new BigDecimal("0.00"), fine);
    }

    @Test
    void calculatingFineDoesNotChargeThePatron() {
        service.calculateOverdueFine("L-1", LocalDate.of(2026, 11, 11));

        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void calculatingFineOfUnknownLoanThrows() {
        assertThrows(LoanNotFoundException.class,
                () -> service.calculateOverdueFine("L-9", LocalDate.of(2026, 11, 11)));
    }

    @Test
    void calculatingFineWithoutDateThrows() {
        assertThrows(InvalidDateException.class, () -> service.calculateOverdueFine("L-1", null));
    }

    // ---------- payFine ----------

    @Test
    void payFineReturnsWhatIsStillUnpaid() {
        student.addFine(new BigDecimal("5.00"));

        BigDecimal stillUnpaid = service.payFine("P-1", new BigDecimal("2.00"));

        assertEquals(new BigDecimal("3.00"), stillUnpaid);
    }

    @Test
    void payingWholeFineClearsIt() {
        student.addFine(new BigDecimal("5.00"));

        service.payFine("P-1", new BigDecimal("5.00"));

        assertFalse(student.hasUnpaidFine());
    }

    @Test
    void payingMoreThanOwedThrows() {
        student.addFine(new BigDecimal("5.00"));

        assertThrows(InvalidPaymentException.class, () -> service.payFine("P-1", new BigDecimal("6.00")));
    }

    @Test
    void payingForUnknownPatronThrows() {
        assertThrows(PatronNotFoundException.class, () -> service.payFine("P-9", new BigDecimal("1.00")));
    }

    // ---------- constructor ----------

    @Test
    void serviceWithoutFineCalculatorCannotBeCreated() {
        InvalidInputException exception = assertThrows(
                InvalidInputException.class,
                () -> new FineService(loans, patrons, null)
        );

        assertEquals("Fine calculator must not be null", exception.getMessage());
    }
}

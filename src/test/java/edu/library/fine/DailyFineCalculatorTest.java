package edu.library.fine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import edu.library.exception.InvalidDateException;
import edu.library.exception.InvalidInputException;
import edu.library.model.item.Book;
import edu.library.model.item.Dvd;
import edu.library.model.loan.Loan;
import edu.library.model.patron.Patron;
import edu.library.policy.FacultyPolicy;
import edu.library.policy.StudentPolicy;

class DailyFineCalculatorTest {

    private static final LocalDate NOV_1 = LocalDate.of(2026, 11, 1);

    private final FineCalculator calculator = new DailyFineCalculator();

    private final Patron student = new Patron("P-1", "Ayşe", new StudentPolicy());
    private final Patron faculty = new Patron("P-2", "Mehmet", new FacultyPolicy());

    @Test
    void itemNotLateHasNoFine() {
        Loan loan = new Loan("L-1", new Book("B-1", "Dune"), student, NOV_1);   // due Nov 22

        BigDecimal fine = calculator.calculateFine(loan, LocalDate.of(2026, 11, 20));

        assertEquals(new BigDecimal("0.00"), fine);
    }

    @Test
    void studentPaysOnePerLateDay() {
        Loan loan = new Loan("L-1", new Dvd("D-1", "Inception"), student, NOV_1);   // due Nov 8

        BigDecimal fine = calculator.calculateFine(loan, LocalDate.of(2026, 11, 13));   // 5 days late

        assertEquals(new BigDecimal("5.00"), fine);
    }

    @Test
    void facultyPaysHalfPerLateDay() {
        Loan loan = new Loan("L-1", new Dvd("D-1", "Inception"), faculty, NOV_1);   // due Nov 8

        BigDecimal fine = calculator.calculateFine(loan, LocalDate.of(2026, 11, 13));   // 5 days late

        assertEquals(new BigDecimal("2.50"), fine);
    }

    @Test
    void fineOfReturnedLoanStopsAtReturnDate() {
        Loan loan = new Loan("L-1", new Dvd("D-1", "Inception"), student, NOV_1);   // due Nov 8
        loan.markReturned(LocalDate.of(2026, 11, 10));   // 2 days late

        BigDecimal fine = calculator.calculateFine(loan, LocalDate.of(2026, 11, 30));

        assertEquals(new BigDecimal("2.00"), fine);
    }

    @Test
    void fineWithoutLoanThrows() {
        InvalidInputException exception = assertThrows(
                InvalidInputException.class,
                () -> calculator.calculateFine(null, NOV_1)
        );

        assertEquals("Loan must not be null", exception.getMessage());
    }

    @Test
    void fineWithoutDateThrows() {
        Loan loan = new Loan("L-1", new Book("B-1", "Dune"), student, NOV_1);

        assertThrows(InvalidDateException.class, () -> calculator.calculateFine(loan, null));
    }
}

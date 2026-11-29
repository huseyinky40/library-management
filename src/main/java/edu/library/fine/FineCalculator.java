package edu.library.fine;

import java.math.BigDecimal;
import java.time.LocalDate;

import edu.library.model.loan.Loan;

/**
 * Calculates the late fine of a loan.
 *
 * Strategy pattern: the services only know this interface.
 * If the library changes how fines work (for example a maximum fine),
 * we write a new FineCalculator and give it to the services;
 * the services themselves do not change.
 */
public interface FineCalculator {

    /**
     * @param loan the loan to check
     * @param asOf the day we are checking on
     * @return the fine, 0.00 if the item is not late
     */
    BigDecimal calculateFine(Loan loan, LocalDate asOf);
}

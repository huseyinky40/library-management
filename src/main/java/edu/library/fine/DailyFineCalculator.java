package edu.library.fine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

import edu.library.model.loan.Loan;
import edu.library.validation.Check;

/**
 * Fine = number of late days x the patron's daily fine.
 *
 * Example: a student (1.00 per day) returns a book 4 days late -> 4.00.
 */
public class DailyFineCalculator implements FineCalculator {

    @Override
    public BigDecimal calculateFine(Loan loan, LocalDate asOf) {
        Check.notNull(loan, "Loan");

        long overdueDays = loan.getOverdueDays(asOf);
        BigDecimal dailyFine = loan.getPatron().getDailyFine();

        return dailyFine
                .multiply(BigDecimal.valueOf(overdueDays))
                .setScale(2, RoundingMode.HALF_UP);
    }
}

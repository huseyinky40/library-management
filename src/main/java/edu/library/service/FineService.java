package edu.library.service;

import java.math.BigDecimal;
import java.time.LocalDate;

import edu.library.fine.FineCalculator;
import edu.library.model.loan.Loan;
import edu.library.model.patron.Patron;
import edu.library.repository.LoanRepository;
import edu.library.repository.PatronRepository;
import edu.library.validation.Check;

/**
 * Calculating and paying late fines.
 */
public class FineService {

    private final LoanRepository loans;
    private final PatronRepository patrons;
    private final FineCalculator fineCalculator;

    public FineService(LoanRepository loans, PatronRepository patrons, FineCalculator fineCalculator) {
        this.loans = Check.notNull(loans, "Loan repository");
        this.patrons = Check.notNull(patrons, "Patron repository");
        this.fineCalculator = Check.notNull(fineCalculator, "Fine calculator");
    }

    /**
     * The late fine of one loan on the given day.
     * For a loan still open, this shows how much the patron would pay if they returned it that day.
     */
    public BigDecimal calculateOverdueFine(String loanId, LocalDate asOf) {
        Loan loan = loans.findById(loanId);

        return fineCalculator.calculateFine(loan, asOf);
    }

    /**
     * Pays some or all of a patron's unpaid fine.
     *
     * @return the fine that is still unpaid after this payment
     */
    public BigDecimal payFine(String patronId, BigDecimal amount) {
        Patron patron = patrons.findById(patronId);

        patron.payFine(amount);
        return patron.getUnpaidFine();
    }
}

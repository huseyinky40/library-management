package edu.library;

import java.math.BigDecimal;
import java.time.LocalDate;

import edu.library.factory.LibraryItemFactory;
import edu.library.factory.PatronFactory;
import edu.library.fine.DailyFineCalculator;
import edu.library.fine.FineCalculator;
import edu.library.model.item.ItemType;
import edu.library.model.item.LibraryItem;
import edu.library.model.loan.Loan;
import edu.library.model.patron.Patron;
import edu.library.model.patron.PatronType;
import edu.library.repository.InMemoryItemRepository;
import edu.library.repository.InMemoryLoanRepository;
import edu.library.repository.InMemoryPatronRepository;
import edu.library.repository.ItemRepository;
import edu.library.repository.LoanRepository;
import edu.library.repository.PatronRepository;
import edu.library.service.CatalogService;
import edu.library.service.FineService;
import edu.library.service.LendingService;
import edu.library.service.PatronService;
import edu.library.validation.Check;

/**
 * The one entry point of the library system.
 *
 * Facade pattern: the work is done by four small services
 * (catalog, patrons, lending, fines). The Library hides them behind
 * one simple class, so a user of the system only needs to know this class.
 * Every method here only passes the call to the right service.
 */
public class Library {

    private final CatalogService catalog;
    private final PatronService patronService;
    private final LendingService lending;
    private final FineService fines;

    public Library(CatalogService catalog, PatronService patronService,
                   LendingService lending, FineService fines) {
        this.catalog = Check.notNull(catalog, "Catalog service");
        this.patronService = Check.notNull(patronService, "Patron service");
        this.lending = Check.notNull(lending, "Lending service");
        this.fines = Check.notNull(fines, "Fine service");
    }

    /**
     * Builds a complete library that keeps its data in memory.
     * All services share the same repositories, so they see the same data.
     */
    public static Library withInMemoryStorage() {
        ItemRepository items = new InMemoryItemRepository();
        PatronRepository patrons = new InMemoryPatronRepository();
        LoanRepository loans = new InMemoryLoanRepository();
        FineCalculator fineCalculator = new DailyFineCalculator();

        return new Library(
                new CatalogService(items, new LibraryItemFactory()),
                new PatronService(patrons, new PatronFactory()),
                new LendingService(items, patrons, loans, fineCalculator),
                new FineService(loans, patrons, fineCalculator));
    }

    // ---------- the six operations of the library ----------

    public LibraryItem addItem(ItemType type, String id, String title) {
        return catalog.addItem(type, id, title);
    }

    public Patron registerPatron(PatronType type, String id, String name) {
        return patronService.registerPatron(type, id, name);
    }

    public Loan borrow(String patronId, String itemId, LocalDate borrowDate) {
        return lending.borrow(patronId, itemId, borrowDate);
    }

    public Loan returnItem(String loanId, LocalDate returnDate) {
        return lending.returnItem(loanId, returnDate);
    }

    public BigDecimal calculateOverdueFine(String loanId, LocalDate asOf) {
        return fines.calculateOverdueFine(loanId, asOf);
    }

    public BigDecimal payFine(String patronId, BigDecimal amount) {
        return fines.payFine(patronId, amount);
    }

    // ---------- looking things up ----------

    public LibraryItem findItem(String itemId) {
        return catalog.findItem(itemId);
    }

    public Patron findPatron(String patronId) {
        return patronService.findPatron(patronId);
    }
}

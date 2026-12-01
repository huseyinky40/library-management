package edu.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.library.exception.DuplicatePatronException;
import edu.library.exception.InvalidInputException;
import edu.library.exception.PatronNotFoundException;
import edu.library.factory.PatronFactory;
import edu.library.model.patron.Patron;
import edu.library.model.patron.PatronType;
import edu.library.repository.InMemoryPatronRepository;
import edu.library.repository.PatronRepository;

class PatronServiceTest {

    private PatronRepository patrons;
    private PatronService service;

    @BeforeEach
    void setUp() {
        patrons = new InMemoryPatronRepository();
        service = new PatronService(patrons, new PatronFactory());
    }

    // ---------- registerPatron ----------

    @Test
    void registerPatronCreatesPatronOfTheGivenType() {
        Patron patron = service.registerPatron(PatronType.FACULTY, "P-2", "Mehmet");

        assertEquals(PatronType.FACULTY, patron.getType());
        assertEquals(10, patron.getBorrowingLimit());
    }

    @Test
    void registeredPatronIsStored() {
        Patron patron = service.registerPatron(PatronType.STUDENT, "P-1", "Ayşe");

        assertSame(patron, patrons.findById("P-1"));
    }

    @Test
    void registeringUsedIdThrows() {
        service.registerPatron(PatronType.STUDENT, "P-1", "Ayşe");

        assertThrows(DuplicatePatronException.class,
                () -> service.registerPatron(PatronType.FACULTY, "P-1", "Mehmet"));
    }

    @Test
    void registeringWithoutTypeThrows() {
        assertThrows(InvalidInputException.class, () -> service.registerPatron(null, "P-1", "Ayşe"));
    }

    // ---------- findPatron and getAllPatrons ----------

    @Test
    void findPatronReturnsTheRegisteredPatron() {
        Patron patron = service.registerPatron(PatronType.STUDENT, "P-1", "Ayşe");

        assertSame(patron, service.findPatron("P-1"));
    }

    @Test
    void findingUnknownPatronThrows() {
        assertThrows(PatronNotFoundException.class, () -> service.findPatron("P-9"));
    }

    @Test
    void getAllPatronsListsEveryRegisteredPatron() {
        Patron ayse = service.registerPatron(PatronType.STUDENT, "P-1", "Ayşe");
        Patron mehmet = service.registerPatron(PatronType.FACULTY, "P-2", "Mehmet");

        assertEquals(List.of(ayse, mehmet), service.getAllPatrons());
    }

    @Test
    void noPatronsAtTheStart() {
        assertTrue(service.getAllPatrons().isEmpty());
    }

    // ---------- constructor ----------

    @Test
    void serviceWithoutFactoryCannotBeCreated() {
        InvalidInputException exception = assertThrows(
                InvalidInputException.class,
                () -> new PatronService(patrons, null)
        );

        assertEquals("Patron factory must not be null", exception.getMessage());
    }
}

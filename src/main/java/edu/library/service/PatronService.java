package edu.library.service;

import java.util.List;

import edu.library.factory.PatronFactory;
import edu.library.model.patron.Patron;
import edu.library.model.patron.PatronType;
import edu.library.repository.PatronRepository;
import edu.library.validation.Check;

/**
 * Registering patrons and looking them up.
 */
public class PatronService {

    private final PatronRepository patrons;
    private final PatronFactory patronFactory;

    public PatronService(PatronRepository patrons, PatronFactory patronFactory) {
        this.patrons = Check.notNull(patrons, "Patron repository");
        this.patronFactory = Check.notNull(patronFactory, "Patron factory");
    }

    /**
     * Creates a new patron of the given type and registers them.
     *
     * @return the new patron
     */
    public Patron registerPatron(PatronType type, String id, String name) {
        Patron patron = patronFactory.create(type, id, name);

        patrons.save(patron);   // throws DuplicatePatronException if the id is used
        return patron;
    }

    /** Finds a patron by id. Throws PatronNotFoundException if there is none. */
    public Patron findPatron(String patronId) {
        return patrons.findById(patronId);
    }

    /** Every registered patron. */
    public List<Patron> getAllPatrons() {
        return patrons.findAll();
    }
}

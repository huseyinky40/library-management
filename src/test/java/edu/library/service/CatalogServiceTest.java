package edu.library.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.library.exception.DuplicateItemException;
import edu.library.exception.InvalidInputException;
import edu.library.exception.ItemNotFoundException;
import edu.library.factory.LibraryItemFactory;
import edu.library.model.item.Dvd;
import edu.library.model.item.ItemType;
import edu.library.model.item.LibraryItem;
import edu.library.repository.InMemoryItemRepository;
import edu.library.repository.ItemRepository;

class CatalogServiceTest {

    private ItemRepository items;
    private CatalogService catalog;

    @BeforeEach
    void setUp() {
        items = new InMemoryItemRepository();
        catalog = new CatalogService(items, new LibraryItemFactory());
    }

    // ---------- addItem ----------

    @Test
    void addItemCreatesItemOfTheGivenType() {
        LibraryItem item = catalog.addItem(ItemType.DVD, "D-1", "Inception");

        assertInstanceOf(Dvd.class, item);
    }

    @Test
    void addedItemIsStored() {
        LibraryItem item = catalog.addItem(ItemType.BOOK, "B-1", "Dune");

        assertSame(item, items.findById("B-1"));
    }

    @Test
    void addingItemWithUsedIdThrows() {
        catalog.addItem(ItemType.BOOK, "B-1", "Dune");

        assertThrows(DuplicateItemException.class,
                () -> catalog.addItem(ItemType.MAGAZINE, "B-1", "Time"));
    }

    @Test
    void addingItemWithoutTitleThrows() {
        assertThrows(InvalidInputException.class, () -> catalog.addItem(ItemType.BOOK, "B-1", ""));
    }

    // ---------- findItem and getAllItems ----------

    @Test
    void findItemReturnsTheAddedItem() {
        LibraryItem item = catalog.addItem(ItemType.BOOK, "B-1", "Dune");

        assertSame(item, catalog.findItem("B-1"));
    }

    @Test
    void findingUnknownItemThrows() {
        assertThrows(ItemNotFoundException.class, () -> catalog.findItem("X-9"));
    }

    @Test
    void getAllItemsListsEveryAddedItem() {
        LibraryItem book = catalog.addItem(ItemType.BOOK, "B-1", "Dune");
        LibraryItem dvd = catalog.addItem(ItemType.DVD, "D-1", "Inception");

        assertEquals(List.of(book, dvd), catalog.getAllItems());
    }

    @Test
    void newCatalogIsEmpty() {
        assertTrue(catalog.getAllItems().isEmpty());
    }

    // ---------- constructor ----------

    @Test
    void catalogWithoutFactoryCannotBeCreated() {
        InvalidInputException exception = assertThrows(
                InvalidInputException.class,
                () -> new CatalogService(items, null)
        );

        assertEquals("Item factory must not be null", exception.getMessage());
    }
}

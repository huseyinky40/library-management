package edu.library.service;

import java.util.List;

import edu.library.factory.LibraryItemFactory;
import edu.library.model.item.ItemType;
import edu.library.model.item.LibraryItem;
import edu.library.repository.ItemRepository;
import edu.library.validation.Check;

/**
 * Adding items to the library and looking them up.
 */
public class CatalogService {

    private final ItemRepository items;
    private final LibraryItemFactory itemFactory;

    public CatalogService(ItemRepository items, LibraryItemFactory itemFactory) {
        this.items = Check.notNull(items, "Item repository");
        this.itemFactory = Check.notNull(itemFactory, "Item factory");
    }

    /**
     * Creates a new item of the given type and adds it to the library.
     *
     * @return the new item
     */
    public LibraryItem addItem(ItemType type, String id, String title) {
        LibraryItem item = itemFactory.create(type, id, title);

        items.save(item);   // throws DuplicateItemException if the id is used
        return item;
    }

    /** Finds an item by id. Throws ItemNotFoundException if there is none. */
    public LibraryItem findItem(String itemId) {
        return items.findById(itemId);
    }

    /** Every item in the library. */
    public List<LibraryItem> getAllItems() {
        return items.findAll();
    }
}

package item_management;

import java.util.Optional;

public interface ItemService {
    static ItemService createWithMemoryRepository() {
        ItemRepository repository = new MemoryItemRepository();
        return new ItemServiceImpl(repository);
    }

    Item createItem(String itemName);

    Optional<Item> getItemById(int itemId);

    Optional<Item> getItemByName(String name);

    void addBaseItem(Item item);

    boolean isBaseItem(Item item);
}

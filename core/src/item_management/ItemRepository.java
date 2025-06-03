package item_management;

import java.util.Optional;

interface ItemRepository {
    // Items
    Item save(String itemName);

    Optional<Item> getItemById(int itemId);

    Optional<Item> getItemByName(String name);

    void update(Item oldItem, String newItemName);

    void delete(Item item);

    // Base Items
    void addBaseItem(Item item);

    void deleteBaseItem(Item item);

    boolean isBaseItem(Item item);

}
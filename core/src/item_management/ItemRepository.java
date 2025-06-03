package item_management;

import java.util.Optional;
import java.util.Set;

public interface ItemRepository {
    // Items
    void addItem(Item item);

    Optional<Item> getItemById(int itemId);
    Optional<Item> getItemByName(String name);

    void updateItem(Item item);

    void deleteItem(int itemId);

    // Base Items
    void addBaseItem(int itemId);

    void deleteBaseItem(int itemId);

    boolean isBaseItem(int itemId);

}

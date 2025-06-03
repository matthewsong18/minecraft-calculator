package item_management;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class MemoryItemRepository implements ItemRepository {
    private final Map<Integer, Item> items = new HashMap<>();
    private final Set<Integer> baseItems = new HashSet<>();

    @Override
    public void addItem(Item item) {
        items.put(item.itemId(), item);
    }

    @Override
    public Item getItem(int itemId) {
        return items.get(itemId);
    }

    @Override
    public void updateItem(Item item) {
        items.put(item.itemId(), item);
    }

    @Override
    public void deleteItem(int itemId) {
        items.remove(itemId);
    }

    @Override
    public void addBaseItem(int itemId) {
        baseItems.add(itemId);
    }

    @Override
    public boolean isBaseItem(int itemId) {
        return baseItems.contains(itemId);
    }

    @Override
    public void deleteBaseItem(int itemId) {
        baseItems.remove(itemId);
    }

}

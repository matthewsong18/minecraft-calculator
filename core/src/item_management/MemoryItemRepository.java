package item_management;

import java.util.*;

public class MemoryItemRepository implements ItemRepository {
    private final Map<Integer, Item> items = new HashMap<>();
    private final Set<Integer> baseItems = new HashSet<>();

    @Override
    public void addItem(Item item) {
        items.put(item.itemId(), item);
    }

    @Override
    public Optional<Item> getItemById(int itemId) {
        if (items.containsKey(itemId)) {
            return Optional.of(items.get(itemId));
        }
        return Optional.empty();
    }

    @Override
    public Optional<Item> getItemByName(String name) {
        return items.values().stream().filter(item -> Objects.equals(item.itemName(), name)).findAny();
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

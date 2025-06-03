package item_management;

import java.util.*;

class MemoryItemRepository implements ItemRepository {
    private final Map<Integer, Item> items = new HashMap<>();
    private final Set<Integer> baseItems = new HashSet<>();
    private int itemIdCounter = 0;

    @Override
    public Item save(String itemName) {
        Item itemToSave = new ItemRecord(newId(), itemName);
        items.put(itemToSave.itemId(), itemToSave);
        return itemToSave;
    }

    private int newId() {
        return itemIdCounter++;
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
    public void update(Item oldItem, String newItemName) {
        Item newItem = new ItemRecord(oldItem.itemId(), newItemName);
        items.put(oldItem.itemId(), newItem);
    }

    @Override
    public void delete(Item item) {
        items.remove(item.itemId());
    }

    @Override
    public void addBaseItem(Item item) {
        baseItems.add(item.itemId());
    }

    @Override
    public void deleteBaseItem(Item item) {
        baseItems.remove(item.itemId());
    }

    @Override
    public boolean isBaseItem(Item item) {
        return baseItems.contains(item.itemId());
    }

}

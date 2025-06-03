package item_management;

import java.util.Optional;

class ItemServiceImpl implements ItemService {
    private final ItemRepository itemRepository;

    ItemServiceImpl(ItemRepository repository) {
        this.itemRepository = repository;
    }

    @Override
    public Item createItem(String itemName) {
        if (!isValidItemName(itemName)) {
            throw new RuntimeException("Invalid item name");
        }

        return itemRepository.save(itemName);
    }

    private boolean isValidItemName(String itemName) {
        return true;
    }

    @Override
    public Optional<Item> getItemById(int itemId) {
        return itemRepository.getItemById(itemId);
    }

    @Override
    public Optional<Item> getItemByName(String name) {
        return itemRepository.getItemByName(name);
    }

    @Override
    public void addBaseItem(Item item) {
        itemRepository.addBaseItem(item);
    }

    @Override
    public boolean isBaseItem(Item item) {
        return itemRepository.isBaseItem(item);
    }
}

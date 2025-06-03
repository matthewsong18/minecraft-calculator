package item_management;

public interface ItemRepository {
    void addItem(Item item);
    Item getItem(int itemId);
    void updateItem(Item item);
    void deleteItem(int itemId);

    void addBaseItem(int itemId);
    boolean isBaseItem(int itemId);
    void deleteBaseItem(int itemId);
}

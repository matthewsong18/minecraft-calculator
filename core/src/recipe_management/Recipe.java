package recipe_management;

import item_management.Item;

import java.util.Map;

public interface Recipe {
    int recipeId();

    Item outputItem();

    int outputQuantity();

    Map<Item, Integer> recipeComponents();
}

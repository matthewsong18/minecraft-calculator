package recipe_management;

import item_management.Item;

import java.util.Map;

public record Recipe(
        int recipeId,
        Item outputItem,
        int outputQuantity,
        Map<Item, Integer> recipeComponents
) {
}

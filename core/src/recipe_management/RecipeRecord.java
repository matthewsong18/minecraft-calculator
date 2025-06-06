package recipe_management;

import item_management.Item;

import java.util.Map;

record RecipeRecord(
        int recipeId,
        Item outputItem,
        int outputQuantity,
        Map<Item, Integer> recipeComponents
) implements Recipe {
}

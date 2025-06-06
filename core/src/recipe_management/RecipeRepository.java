package recipe_management;

import item_management.Item;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

interface RecipeRepository {
    Recipe save(Item outputItem, int outputQuantity, Map<Item, Integer> recipeComponents);

    Optional<Recipe> getRecipeById(int recipeId);

    Set<Recipe> getRecipesByItem(Item outputItem);

    void addItemDefaultRecipe(Recipe recipe);

    Optional<Recipe> getItemDefaultRecipe(Item item);

}

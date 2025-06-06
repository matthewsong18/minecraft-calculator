package recipe_management;

import item_management.Item;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

public interface RecipeService {
    static RecipeService createWithMemoryRepository() {
        RecipeRepository repository = new MemoryRecipeRepository();
        return new RecipeServiceImpl(repository);
    }

    Recipe createRecipe(Item outputItem, int outputQuantity, Map<Item, Integer> recipeComponents);

    Optional<Recipe> getRecipeById(int recipeId);

    Set<Recipe> getRecipesForItem(Item item);

    void addItemDefaultRecipe(Recipe recipe);

    Optional<Recipe> getItemDefaultRecipe(Item item);
}

package recipe_management;

import item_management.Item;

public interface RecipeRepository {
    void addRecipe(Recipe recipe);
    Recipe getRecipe(int id);
    void updateRecipe(Recipe recipe);

    void addDefaultRecipe(int recipeId);
    Recipe getDefaultRecipe(Item item);
    void updateDefaultRecipe(int recipeId);
}

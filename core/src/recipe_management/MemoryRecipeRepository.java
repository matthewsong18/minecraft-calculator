package recipe_management;

import item_management.Item;

import java.util.HashMap;
import java.util.Map;

public class MemoryRecipeRepository implements RecipeRepository {
    private final Map<Integer, Recipe> recipes = new HashMap<>();
    private final Map<Item, Integer> defaultRecipes = new HashMap<>();

    @Override
    public void addRecipe(Recipe recipe) {
        recipes.put(recipe.recipeId(), recipe);
    }

    @Override
    public Recipe getRecipe(int id) {
        return recipes.get(id);
    }

    @Override
    public void updateRecipe(Recipe recipe) {
        recipes.put(recipe.recipeId(), recipe);
    }

    @Override
    public void deleteRecipe(int id) {
        recipes.remove(id);
    }

    @Override
    public void addDefaultRecipe(int recipeId) {
        Item item = recipes.get(recipeId).outputItem();
        defaultRecipes.put(item, recipeId);
    }

    @Override
    public Recipe getDefaultRecipe(Item item) {
        int recipeId = defaultRecipes.get(item);
        return recipes.get(recipeId);
    }

    @Override
    public void updateDefaultRecipe(int recipeId) {
        addDefaultRecipe(recipeId);
    }

    @Override
    public void removeDefaultRecipe(int recipeId) {
        Item item = recipes.get(recipeId).outputItem();
        defaultRecipes.remove(item);
    }
}

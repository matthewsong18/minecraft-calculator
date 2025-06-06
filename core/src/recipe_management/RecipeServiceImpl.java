package recipe_management;

import item_management.Item;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

class RecipeServiceImpl implements RecipeService {
    private final RecipeRepository recipeRepository;

    RecipeServiceImpl(RecipeRepository recipeRepository) {
        this.recipeRepository = recipeRepository;
    }

    @Override
    public Recipe createRecipe(Item outputItem, int outputQuantity, Map<Item, Integer> recipeComponents) {
        return recipeRepository.save(outputItem, outputQuantity, recipeComponents);
    }

    @Override
    public Optional<Recipe> getRecipeById(int recipeId) {
        return recipeRepository.getRecipeById(recipeId);
    }

    @Override
    public Set<Recipe> getRecipesForItem(Item item) {
        return recipeRepository.getRecipesByItem(item);
    }

    @Override
    public void addItemDefaultRecipe(Recipe recipe) {
        recipeRepository.addItemDefaultRecipe(recipe);
    }

    @Override
    public Optional<Recipe> getItemDefaultRecipe(Item item) {
        return recipeRepository.getItemDefaultRecipe(item);
    }
}

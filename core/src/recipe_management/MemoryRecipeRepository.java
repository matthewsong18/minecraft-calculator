package recipe_management;

import item_management.Item;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

class MemoryRecipeRepository implements RecipeRepository {
    private final Map<Integer, Recipe> recipes = new HashMap<>();
    private final Map<Item, Integer> defaultRecipes = new HashMap<>();
    private int recipeIdCounter = 0;

    @Override
    public Recipe save(Item outputItem, int outputQuantity, Map<Item, Integer> recipeComponents) {
        Recipe newRecipe = new RecipeRecord(newId(), outputItem, outputQuantity, recipeComponents);
        recipes.put(newRecipe.recipeId(), newRecipe);
        return newRecipe;
    }

    private int newId() {
        return recipeIdCounter++;
    }

    @Override
    public Optional<Recipe> getRecipeById(int recipeId) {
        return Optional.ofNullable(recipes.get(recipeId));
    }

    @Override
    public Set<Recipe> getRecipesByItem(Item outputItem) {
        return recipes.values().parallelStream().filter(recipe -> recipe.outputItem().equals(outputItem))
                .collect(Collectors.toSet());
    }

    @Override
    public void addItemDefaultRecipe(Recipe recipe) {
        Item item = recipes.get(recipe.recipeId()).outputItem();
        defaultRecipes.put(item, recipe.recipeId());
    }

    @Override
    public Optional<Recipe> getItemDefaultRecipe(Item item) {
        int recipeId = defaultRecipes.get(item);
        return getRecipeById(recipeId);
    }

}

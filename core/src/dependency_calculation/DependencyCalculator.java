package dependency_calculation;

import item_management.Item;
import item_management.ItemRepository;
import recipe_management.Recipe;
import recipe_management.RecipeRepository;

import java.util.*;

public class DependencyCalculator {
    private final ItemRepository itemRepository;
    private final RecipeRepository recipeRepository;

    public DependencyCalculator(ItemRepository itemRepository, RecipeRepository recipeRepository) {
        this.itemRepository = itemRepository;
        this.recipeRepository = recipeRepository;
    }

    public DependencyNode calculateFullTree(Item item, Integer quantityRequired) {
        if (itemRepository.isBaseItem(item.itemId())) {
            return new DependencyNode(item, null, null, 0, quantityRequired);
        }

        Recipe defaultRecipe = recipeRepository.getDefaultRecipe(item);
        Set<DependencyNode> dependencies = new HashSet<>();
        defaultRecipe.recipeComponents().forEach((component, amount) -> {
            dependencies.add(calculateFullTree(component, amount));
        });

        return new DependencyNode(item, defaultRecipe, dependencies, 0, quantityRequired);
    }
}

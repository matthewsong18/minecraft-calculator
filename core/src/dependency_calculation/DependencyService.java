package dependency_calculation;

import item_management.Item;
import item_management.ItemRepository;
import recipe_management.RecipeRepository;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Queue;

public class DependencyService {
    private final DependencyCalculator dependencyCalculator;

    public DependencyService(ItemRepository itemRepository, RecipeRepository recipeRepository) {
        dependencyCalculator = new DependencyCalculator(itemRepository, recipeRepository);
    }

    public DependencyNode getDependencyTree(Item desiredItem, Integer desiredAmount) {
        if (desiredItem == null || desiredAmount == null) {
            throw new IllegalArgumentException("Inputs cannot be null");
        }
        if (desiredAmount < 0) {
            throw new IllegalArgumentException("The desired amount cannot be negative");
        }
        if (desiredAmount == 0) {
            throw new IllegalArgumentException("The desired amount cannot be zero");
        }

        return dependencyCalculator.calculateFullTree(desiredItem, desiredAmount);
    }

    public HashMap<Item, Integer> getBaseItemsFlatMap(DependencyNode root) {
        return dependencyCalculator.calculateFlatMap(root);
    }
}

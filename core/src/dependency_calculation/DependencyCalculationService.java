package dependency_calculation;

import item_management.Item;
import item_management.ItemRepository;
import recipe_management.RecipeRepository;

public class DependencyCalculationService {
    private final DependencyCalculator dependencyCalculator;

    public DependencyCalculationService(ItemRepository itemRepository, RecipeRepository recipeRepository) {
        dependencyCalculator = new DependencyCalculator(itemRepository, recipeRepository);
    }

    public DependencyNode execute(Item desiredItem, Integer desiredAmount) {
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
}

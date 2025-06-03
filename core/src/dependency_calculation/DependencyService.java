package dependency_calculation;

import item_management.Item;
import item_management.ItemService;
import recipe_management.RecipeRepository;

import java.util.Map;

public class DependencyService {
    private final ItemService itemService;
    private final DependencyCalculator dependencyCalculator;

    public DependencyService(ItemService itemService, RecipeRepository recipeRepository) {
        this.itemService = itemService;
        dependencyCalculator = new DependencyCalculator(itemService, recipeRepository);
    }

    public CalculationResult calculateDependencies(Item targetItem, int quantity) {
        if (targetItem == null) {
            throw new IllegalArgumentException("Inputs cannot be null");
        }
        if (quantity < 0) {
            throw new IllegalArgumentException("The desired amount cannot be negative");
        }
        if (quantity == 0) {
            throw new IllegalArgumentException("The desired amount cannot be zero");
        }
        if (itemService.getItemById(targetItem.itemId()).isEmpty()) {
            throw new IllegalArgumentException("Item with id " + targetItem.itemId() + " not found");
        }

        DependencyNode rootNode = dependencyCalculator.calculateFullTree(targetItem, quantity);
        Map<Item, Integer> flatMap = dependencyCalculator.generateFlatMapFrom(rootNode);

        return new CalculationResult(rootNode, flatMap);
    }

    public DependencyNode updateItemAmountOwned(Item targetItem, int newQuantityOwned, DependencyNode dependencyTree) {
        if (targetItem == null || dependencyTree == null) {
            throw new IllegalArgumentException("Inputs cannot be null");
        }
        if (newQuantityOwned < 0) {
            throw new IllegalArgumentException("The desired amount cannot be negative");
        }
        if (itemService.getItemById(targetItem.itemId()).isEmpty()) {
            throw new IllegalArgumentException("Item with id " + targetItem.itemId() + " not found");
        }

        return dependencyCalculator.updateDependencyTree(targetItem, newQuantityOwned, dependencyTree);
    }

}

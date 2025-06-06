package dependency_calculation;

import item_management.Item;
import item_management.ItemService;
import recipe_management.Recipe;
import recipe_management.RecipeService;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

class DependencyCalculator {
    private final ItemService itemService;
    private final RecipeService recipeService;

    public DependencyCalculator(ItemService itemService, RecipeService recipeService) {
        this.itemService = itemService;
        this.recipeService = recipeService;
    }

    private static int getRemainingQuantityRequired(Item item,
                                                    Integer quantityRequired,
                                                    HashMap<Item, Integer> ownedItems) {
        int remainingQuantityRequired;
        boolean ownedItemsIsNotEmpty = !ownedItems.isEmpty();
        boolean itemIsOwned = ownedItems.containsKey(item);

        if (ownedItemsIsNotEmpty && itemIsOwned) {
            remainingQuantityRequired = quantityRequired - ownedItems.get(item);
        } else {
            remainingQuantityRequired = quantityRequired;
        }
        return remainingQuantityRequired;
    }

    DependencyNode updateDependencyTree(Item targetItem, Integer newQuantityOwned, DependencyNode dependencyTree) {
        HashMap<Item, Integer> ownedItems = DependencyNode.getOwnedItems(dependencyTree);
        ownedItems.put(targetItem, newQuantityOwned);

        // Create a new dependency tree with updated information
        return this.calculateFullTree(dependencyTree.item(), dependencyTree.quantityRequired(), ownedItems);
    }

    DependencyNode calculateFullTree(Item item, Integer quantityRequired) {
        return calculateFullTree(item, quantityRequired, new HashMap<>());
    }

    DependencyNode calculateFullTree(Item item, Integer quantityRequired, HashMap<Item, Integer> ownedItems) {
        if (itemService.isBaseItem(item)) {
            int quantityOwned = ownedItems.getOrDefault(item, 0);
            return new DependencyNode(item, null, new HashMap<>(0), quantityOwned, quantityRequired);
        }


        int remainingQuantityRequired = getRemainingQuantityRequired(item, quantityRequired, ownedItems);

        // Check if requirement is met
        if (remainingQuantityRequired <= 0) {
            return new DependencyNode(item, null, new HashMap<>(0), ownedItems.get(item), quantityRequired);
        }

        return getDependencyNode(item, quantityRequired, remainingQuantityRequired, ownedItems);
    }

    private DependencyNode getDependencyNode(Item item,
                                             Integer quantityRequired,
                                             int remainingQuantityRequired, HashMap<Item, Integer> ownedItems) {

        Recipe defaultRecipe = recipeService.getItemDefaultRecipe(item).orElseThrow(
                () -> new IllegalStateException("Default recipe not found.")
        );
        Map<Item, DependencyNode> dependencies = new HashMap<>();

        int multiplier;

        // Calculate the number of times item needs to be crafted
        if (remainingQuantityRequired > defaultRecipe.outputQuantity()) {
            multiplier = Math.ceilDiv(remainingQuantityRequired, defaultRecipe.outputQuantity());
        } else {
            multiplier = 1;
        }

        // Calculate the children nodes
        defaultRecipe.recipeComponents()
                .forEach((component, amount) -> dependencies.put(component,
                        calculateFullTree(component, amount * multiplier, ownedItems)));

        // Create the current node
        int quantityOwned = quantityRequired - remainingQuantityRequired;
        return new DependencyNode(item, defaultRecipe, dependencies, quantityOwned,
                quantityRequired);
    }

    HashMap<Item, Integer> generateFlatMapFrom(DependencyNode root) {
        HashMap<Item, Integer> flatList = new HashMap<>();
        Queue<DependencyNode> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            DependencyNode current = queue.poll();
            boolean dependenciesAreNotEmpty = !current.dependencies().isEmpty();
            if (dependenciesAreNotEmpty) {
                queue.addAll(current.dependencies().values());
                continue;
            }

            if (flatList.containsKey(current.item())) {
                flatList.put(current.item(),
                        flatList.get(current.item()) + current.quantityRequired());
            } else {
                flatList.put(current.item(), current.quantityRequired());
            }
        }

        return flatList;
    }
}

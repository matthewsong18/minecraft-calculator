package dependency_calculation;

import item_management.Item;
import item_management.ItemRepository;
import recipe_management.Recipe;
import recipe_management.RecipeRepository;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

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
        Map<Item, DependencyNode> dependencies = new HashMap<>();

        // Calculate dependencies and amount required
        int multiplier;
        if (quantityRequired > defaultRecipe.outputQuantity()) {
            multiplier = Math.ceilDiv(quantityRequired, defaultRecipe.outputQuantity());
        } else {
            multiplier = 1;
        }
        defaultRecipe.recipeComponents().forEach((component, amount) -> {
            dependencies.put(component, calculateFullTree(component, amount * multiplier));
        });

        return new DependencyNode(item, defaultRecipe, dependencies, 0, quantityRequired);
    }

    public DependencyNode calculateChildren(Item item, Integer quantityRequired) {
        if (itemRepository.isBaseItem(item.itemId())) {
            return new DependencyNode(item, null, null, 0, quantityRequired);
        }

        Recipe defaultRecipe = recipeRepository.getDefaultRecipe(item);
        Map<Item, DependencyNode> dependencies = new HashMap<>();
        defaultRecipe.recipeComponents().forEach((component, amount) -> {
            dependencies.put(component, new DependencyNode(component, null, null, 0, amount));
        });

        return new DependencyNode(item, defaultRecipe, dependencies, 0, quantityRequired);
    }

    public HashMap<Item, Integer> calculateFlatMap(DependencyNode root) {
        HashMap<Item, Integer> flatList = new HashMap<>();
        Queue<DependencyNode> queue = new LinkedList<>();
        queue.add(root);
        while (!queue.isEmpty()) {
            DependencyNode current = queue.poll();
            if (current.dependencies() != null) {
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

package dependency_calculation;

import item_management.Item;
import recipe_management.Recipe;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

public record DependencyNode(
        int dependencyId,
        Item item,
        Recipe chosenRecipe,
        Map<Item, DependencyNode> dependencies,
        int quantityOwned,
        int quantityRequired) {

    DependencyNode(Item item,
                   Recipe chosenRecipe,
                   Map<Item, DependencyNode> dependencies,
                   int quantityOwned,
                   int quantityRequired) {
        this(-1, item, chosenRecipe, dependencies, quantityOwned, quantityRequired);
    }

    public static HashMap<Item, Integer> getOwnedItems(DependencyNode root) {
        // Calculate owned items
        HashMap<Item, Integer> ownedItems = new HashMap<>();
        Queue<DependencyNode> queue = new LinkedList<>();
        queue.add(root);

        // BFS for owned items
        while (!queue.isEmpty()) {
            DependencyNode node = queue.poll();

            // Update BFS Queue
            if (!node.dependencies().isEmpty()) {
                queue.addAll(node.dependencies().values());
            }

            // Check if item is owned
            if (node.quantityOwned() <= 0) {
                continue;
            }

            // Update ownedItems
            ownedItems.put(node.item(), node.quantityOwned());
        }
        return ownedItems;
    }
}
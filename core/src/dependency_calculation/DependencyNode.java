package dependency_calculation;

import item_management.Item;
import recipe_management.Recipe;

import java.util.Map;

public record DependencyNode(
        int dependencyId,
        Item item,
        Recipe chosenRecipe,
        Map<Item, DependencyNode> dependencies,
        int quantityOwned,
        int quantityRequired) {

    public DependencyNode(Item item,
                          Recipe chosenRecipe,
                          Map<Item, DependencyNode> dependencies,
                          int quantityOwned,
                          int quantityRequired) {
        this(-1, item, chosenRecipe, dependencies, quantityOwned, quantityRequired);
    }
}
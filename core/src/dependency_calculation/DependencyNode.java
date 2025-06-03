package dependency_calculation;

import item_management.Item;
import recipe_management.Recipe;

import java.util.Set;

public record DependencyNode(Item item,
                             Recipe chosenRecipe,
                             Set<DependencyNode> dependencies,
                             int quantityOwned,
                             int quantityRequired) {
}
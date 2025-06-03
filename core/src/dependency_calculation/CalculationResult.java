package dependency_calculation;

import item_management.Item;

import java.util.Map;

public record CalculationResult(
        DependencyNode dependencyTree,
        Map<Item, Integer> baseItemsNeeded
) {
}

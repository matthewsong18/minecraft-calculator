import dependency_calculation.CalculationResult;
import dependency_calculation.DependencyNode;
import dependency_calculation.DependencyService;
import item_management.Item;
import item_management.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import recipe_management.MemoryRecipeRepository;
import recipe_management.Recipe;
import recipe_management.RecipeRepository;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

class DependencyServiceTest {

    int itemIdCounter;
    int recipeIdCounter;

    @BeforeEach
    void setUp() {
        itemIdCounter = 0;
        recipeIdCounter = 0;
    }

    @Test
    void baseItem() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        Item stick = itemService.createItem("stick");
        itemService.addBaseItem(stick);
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        DependencyService service = new DependencyService(itemService, recipeRepository);
        DependencyNode dependencies = service.calculateDependencies(stick, 1).dependencyTree();
        assertNotNull(dependencies, "Dependencies should not be null");
        assertEquals(dependencies.item(), stick, "Item should be equal to stick");
        assertNull(dependencies.chosenRecipe(), "Chosen recipe should be null for base items");
        assertTrue(dependencies.dependencies().isEmpty(), "Dependencies should be empty for base items");
        assertEquals(1, dependencies.quantityRequired(), "Quantity required should be 1");
    }

    @Test
    void invalidArguments() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        DependencyService service = new DependencyService(itemService, recipeRepository);
        Item stick = itemService.createItem("stick");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(null, 1),
                "Item should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(stick, 0),
                "Desired amount should not be zero");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(stick, -1),
                "Desired amount should not be negative");
    }

    @Test
    void oneBranchDeepRecipe() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        addItems(itemService, recipeRepository);

        Item item_oak_plank = itemService.getItemByName("oak_plank").orElseThrow();
        Item item_oak_log = itemService.getItemByName("oak_log").orElseThrow();

        DependencyNode tree;
        tree = new DependencyService(itemService, recipeRepository).calculateDependencies(item_oak_plank, 1)
                .dependencyTree();

        assertEquals(item_oak_plank, tree.item());
        assertTrue(tree.dependencies().containsKey(item_oak_log));
    }

    void addItems(ItemService itemService, RecipeRepository recipeRepository) {
        // Create Items
        Item item_oak_plank = itemService.createItem("oak_plank");

        Item item_oak_log = itemService.createItem("oak_log");
        itemService.addBaseItem(item_oak_log);

        Item item_redstone_dust = itemService.createItem("redstone_dust");
        itemService.addBaseItem(item_redstone_dust);

        Item item_cobblestone = itemService.createItem("cobblestone");
        itemService.addBaseItem(item_cobblestone);

        Item item_iron_ingot = itemService.createItem("iron_ingot");
        itemService.addBaseItem(item_iron_ingot);

        Item item_piston = itemService.createItem("piston");

        // Recipes
        Map<Item, Integer> oak_plank_components = new HashMap<>();
        oak_plank_components.put(item_oak_log, 1);
        Recipe recipe_oak_plank = new Recipe(recipeIdCounter++, item_oak_plank, 4, oak_plank_components);

        Map<Item, Integer> piston_components = new HashMap<>();
        piston_components.put(item_cobblestone, 4);
        piston_components.put(item_oak_plank, 3);
        piston_components.put(item_redstone_dust, 1);
        piston_components.put(item_iron_ingot, 1);
        Recipe recipe_piston = new Recipe(recipeIdCounter++, item_piston, 1, piston_components);

        // Adding recipes to repository
        recipeRepository.addRecipe(recipe_oak_plank);
        recipeRepository.addDefaultRecipe(recipe_oak_plank.recipeId());

        recipeRepository.addRecipe(recipe_piston);
        recipeRepository.addDefaultRecipe(recipe_piston.recipeId());
    }

    @Test
    void flatMapRequirements() {
        // Testing a piston

        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        addItems(itemService, recipeRepository);

        // Calculate Dependency Tree
        DependencyService service = new DependencyService(itemService, recipeRepository);
        Item item_piston = itemService.getItemByName("piston").orElseThrow();
        CalculationResult result = service.calculateDependencies(item_piston, 3);

        // Calculate Flatmap
        Map<Item, Integer> baseItemsFlatMap = result.baseItemsNeeded();
        assertEquals(4, baseItemsFlatMap.size());
        Item item_redstone_dust = itemService.getItemByName("redstone_dust").orElseThrow();
        assertEquals(3, baseItemsFlatMap.get(item_redstone_dust).intValue());
        Item item_cobblestone = itemService.getItemByName("cobblestone").orElseThrow();
        assertEquals(12, baseItemsFlatMap.get(item_cobblestone).intValue());
        Item item_iron_ingot = itemService.getItemByName("iron_ingot").orElseThrow();
        assertEquals(3, baseItemsFlatMap.get(item_iron_ingot).intValue());
        Item item_oak_log = itemService.getItemByName("oak_log").orElseThrow();
        assertEquals(3, baseItemsFlatMap.get(item_oak_log).intValue());
    }

    @Test
    void updatingCollectedItems() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeRepository recipeRepository = new MemoryRecipeRepository();
        addItems(itemService, recipeRepository);
        DependencyService dependencyService = new DependencyService(itemService, recipeRepository);

        Item item_piston = itemService.getItemByName("piston").orElseThrow();
        CalculationResult result = dependencyService.calculateDependencies(item_piston, 3);

        Item item_oak_plank = itemService.getItemByName("oak_plank").orElseThrow();

        int totalItemDependencies = totalUniqueItems(result.dependencyTree());
        assertEquals(5, totalItemDependencies);

        DependencyNode updatedTree = dependencyService.updateItemAmountOwned(item_oak_plank, 9,
                result.dependencyTree());
        int updatedTotalItemDependencies = totalUniqueItems(updatedTree);
        assertEquals(4, updatedTotalItemDependencies);
    }

    private int totalUniqueItems(DependencyNode tree) {
        Set<DependencyNode> dependencies = new HashSet<>();
        Queue<DependencyNode> queue = new LinkedList<>();
        queue.add(tree);

        while (!queue.isEmpty()) {
            DependencyNode node = queue.poll();
            boolean dependenciesAreNotEmpty = !node.dependencies().isEmpty();
            if (dependenciesAreNotEmpty) {
                queue.addAll(node.dependencies().values());
            }

            if (dependencies.contains(node)) {
                continue;
            }
            dependencies.add(node);
        }

        return dependencies.size() - 1;
    }
}
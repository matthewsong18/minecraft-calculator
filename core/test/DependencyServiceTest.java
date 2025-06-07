import dependency_calculation.CalculationResult;
import dependency_calculation.DependencyNode;
import dependency_calculation.DependencyService;
import item_management.Item;
import item_management.ItemService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import recipe_management.Recipe;
import recipe_management.RecipeService;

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
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        DependencyService service = new DependencyService(itemService, recipeService);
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
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        DependencyService service = new DependencyService(itemService, recipeService);
        Item stick = itemService.createItem("stick");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(null, 1),
                "Item should not be null");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(stick, 0),
                "Desired amount should not be zero");

        assertThrows(IllegalArgumentException.class, () -> service.calculateDependencies(stick, -1),
                "Desired amount should not be negative");
    }

    @Test
    void oneNestedRecipe() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        addItems(itemService, recipeService);

        Item item_oak_plank = itemService.getItemByName("oak_plank").orElseThrow();
        Item item_oak_log = itemService.getItemByName("oak_log").orElseThrow();

        DependencyNode tree;
        tree = new DependencyService(itemService, recipeService).calculateDependencies(item_oak_plank, 1)
                .dependencyTree();

        assertEquals(item_oak_plank, tree.item());
        assertTrue(tree.dependencies().containsKey(item_oak_log));
    }

    void addItems(ItemService itemService, RecipeService recipeService) {
        // Create Items
        Item item_oak_plank = itemService.createItem("oak_plank");

        Item item_oak_log = itemService.createItem("oak_log");
        itemService.addBaseItem(item_oak_log);

        Item item_stick = itemService.createItem("stick");

        Item item_redstone_dust = itemService.createItem("redstone_dust");
        itemService.addBaseItem(item_redstone_dust);

        Item item_cobblestone = itemService.createItem("cobblestone");
        itemService.addBaseItem(item_cobblestone);

        Item item_iron_ingot = itemService.createItem("iron_ingot");
        itemService.addBaseItem(item_iron_ingot);

        Item item_piston = itemService.createItem("piston");

        Item item_cherry_plank = itemService.createItem("cherry_plank");
        Item item_cherry_log = itemService.createItem("cherry_log");
        itemService.addBaseItem(item_cherry_log);

        Item item_iron_pickaxe = itemService.createItem("iron_pickaxe");

        // Recipes
        Map<Item, Integer> oak_plank_components = new HashMap<>();
        oak_plank_components.put(item_oak_log, 1);
        Recipe recipe_oak_plank = recipeService.createRecipe(item_oak_plank, 4, oak_plank_components);
        recipeService.addItemDefaultRecipe(recipe_oak_plank);

        Map<Item, Integer> cherry_plank_components = new HashMap<>();
        cherry_plank_components.put(item_cherry_log, 1);
        Recipe recipe_cherry_plank = recipeService.createRecipe(item_cherry_plank, 4, cherry_plank_components);
        recipeService.addItemDefaultRecipe(recipe_cherry_plank);

        Map<Item, Integer> piston_components = new HashMap<>();
        piston_components.put(item_cobblestone, 4);
        piston_components.put(item_oak_plank, 3);
        piston_components.put(item_redstone_dust, 1);
        piston_components.put(item_iron_ingot, 1);
        Recipe recipe_piston = recipeService.createRecipe(item_piston, 1, piston_components);
        recipeService.addItemDefaultRecipe(recipe_piston);

        Map<Item, Integer> piston_components_alt_cherry = new HashMap<>(Map.copyOf(piston_components));
        piston_components_alt_cherry.remove(item_oak_plank);
        piston_components_alt_cherry.put(item_cherry_plank, 3);
        recipeService.createRecipe(item_piston, 1, piston_components_alt_cherry);

        Map<Item, Integer> stick_components = new HashMap<>();
        stick_components.put(item_oak_plank, 2);
        Recipe recipe_stick = recipeService.createRecipe(item_stick, 4, stick_components);
        recipeService.addItemDefaultRecipe(recipe_stick);

        Map<Item, Integer> iron_pickaxe_components = new HashMap<>();
        iron_pickaxe_components.put(item_iron_ingot, 3);
        iron_pickaxe_components.put(item_stick, 2);
        Recipe recipe_iron_pickaxe = recipeService.createRecipe(item_iron_pickaxe, 1, iron_pickaxe_components);
        recipeService.addItemDefaultRecipe(recipe_iron_pickaxe);
    }

    @Test
    void threeNestedRecipe() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        addItems(itemService, recipeService);
        DependencyService dependencyService = new DependencyService(itemService, recipeService);

        Item item_iron_pickaxe = itemService.getItemByName("iron_pickaxe").orElseThrow();
        CalculationResult result = dependencyService.calculateDependencies(item_iron_pickaxe, 1);
        DependencyNode dependencyTree = result.dependencyTree();
        int totalUniqueItems = totalUniqueItems(dependencyTree);

        assertEquals(4, totalUniqueItems);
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

    @Test
    void flatMapRequirements() {
        // Testing a piston

        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        addItems(itemService, recipeService);

        // Calculate Dependency Tree
        DependencyService service = new DependencyService(itemService, recipeService);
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
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        addItems(itemService, recipeService);
        DependencyService dependencyService = new DependencyService(itemService, recipeService);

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

    @Test
    void changingDefaultRecipe() {
        ItemService itemService = ItemService.createWithMemoryRepository();
        RecipeService recipeService = RecipeService.createWithMemoryRepository();
        addItems(itemService, recipeService);
        Item item_piston = itemService.getItemByName("piston").orElseThrow();
        Item item_cherry_plank = itemService.getItemByName("cherry_plank").orElseThrow();
        Set<Recipe> pistonRecipes = recipeService.getRecipesForItem(item_piston);
        Recipe alt_piston_recipe = pistonRecipes.stream()
                .filter(recipe -> recipe.recipeComponents().containsKey(item_cherry_plank))
                .findAny()
                .orElseThrow();
        recipeService.addItemDefaultRecipe(alt_piston_recipe);

        DependencyService dependencyService = new DependencyService(itemService, recipeService);

        CalculationResult result = dependencyService.calculateDependencies(item_piston, 3);
        Map<Item, Integer> baseItemsFlatMap = result.baseItemsNeeded();

        Item item_cherry_log = itemService.getItemByName("cherry_log").orElseThrow();
        assertTrue(baseItemsFlatMap.containsKey(item_cherry_log));
    }
}